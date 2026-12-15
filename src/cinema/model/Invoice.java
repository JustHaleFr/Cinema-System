package cinema.model;

import java.io.Serializable;

// The invoice shows how much was paid and how.
public class Invoice implements Serializable {
    private static final long serialVersionUID = 1L;

    private Booking booking;

    public Invoice(Booking booking) {
        this.booking = booking;
    }

    public Booking getBooking() { return booking; }

    @Override
    public String toString() {
        return "INVOICE I-" + booking.getId() + "\n"
                + "Customer: " + booking.getUsername() + "\n"
                + "Number of seats: " + booking.getSeats().size() + "\n"
                + "Payment: " + booking.getPaymentMethod() + "\n"
                + "Total: " + String.format("%.2f", booking.getTotal()) + "\n";
    }
}
