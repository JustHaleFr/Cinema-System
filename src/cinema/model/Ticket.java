package cinema.model;

import java.io.Serializable;

// The ticket that the customer shows at the door.
public class Ticket implements Serializable {
    private static final long serialVersionUID = 1L;

    private Booking booking;
    private String showText;    // movie, hall and time of the show

    public Ticket(Booking booking, String showText) {
        this.booking = booking;
        this.showText = showText;
    }

    public Booking getBooking() { return booking; }

    @Override
    public String toString() {
        return "TICKET T-" + booking.getId() + "\n"
                + "Customer: " + booking.getUsername() + "\n"
                + showText + "\n"
                + "Seats: " + booking.getSeats().toString() + "\n";
    }
}
