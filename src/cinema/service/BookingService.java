package cinema.service;

import cinema.exceptions.BusinessException;
import cinema.exceptions.PaymentException;
import cinema.exceptions.SeatNotAvailableException;
import cinema.model.Booking;
import cinema.model.Show;
import cinema.payment.PaymentStrategy;
import cinema.repository.DataStore;

import java.io.IOException;
import java.util.ArrayList;

public class BookingService {
    private DataStore ds;
    private ShowService showService;
    private NotificationService notificationService;

    public BookingService(DataStore ds, ShowService showService, NotificationService notificationService) {
        this.ds = ds;
        this.showService = showService;
        this.notificationService = notificationService;
    }

    // Changes the text "1-1, 1-2" to a list of seats.
    public ArrayList<String> readSeats(String text) {
        ArrayList<String> seats = new ArrayList<String>();
        String[] parts = text.split(",");
        for (int i = 0; i < parts.length; i++) {
            if (!parts[i].trim().isEmpty()) {
                seats.add(parts[i].trim());
            }
        }
        return seats;
    }

    // synchronized: two users can never buy the same seat at the same time.
    // All the screens and all the network clients use the SAME BookingService object.
    public synchronized Booking reserveAndPay(String username, int showId, ArrayList<String> seats,
                                              PaymentStrategy payment) throws BusinessException, IOException {
        if (ds.getUser(username) == null) {
            throw new BusinessException("User not found");
        }
        Show show = ds.getShow(showId);
        if (show == null) {
            throw new BusinessException("Show not found");
        }
        if (seats.size() == 0) {
            throw new BusinessException("No seats selected");
        }

        // 1) check the seats and calculate the total
        double total = 0;
        for (int i = 0; i < seats.size(); i++) {
            String seat = seats.get(i);
            if (!show.seatExists(seat)) {
                throw new SeatNotAvailableException("Invalid seat: " + seat);
            }
            if (!show.isAvailable(seat)) {
                throw new SeatNotAvailableException("Seat already sold: " + seat);
            }
            for (int j = 0; j < i; j++) {
                if (seats.get(j).equals(seat)) {
                    throw new SeatNotAvailableException("Seat written twice: " + seat);
                }
            }
            total += show.getPrice(seat);
        }

        // 2) pay (polymorphism: cash or visa)
        if (!payment.pay(total)) {
            throw new PaymentException("Payment failed. Card must be 16 digits and CVV 3 digits");
        }

        // 3) store the booking, the ticket and the invoice, then notify the user
        //    (send() also saves everything in the file)
        Booking b = ds.addBooking(username, show, seats, total, payment.getMethodName(),
                showService.showText(show));
        notificationService.send(username, "Booking " + b.getId() + " is done. Total = "
                + String.format("%.2f", total));
        return b;
    }

    // All the tickets and invoices of one user.
    public String myBookings(String username) {
        String text = "";
        for (Booking b : ds.getBookings()) {
            if (b.getUsername().equals(username)) {
                text += ds.getReceipt(b.getId()) + "----------------------------\n";
            }
        }
        if (text.isEmpty()) {
            text = "No bookings yet.";
        }
        return text;
    }
}
