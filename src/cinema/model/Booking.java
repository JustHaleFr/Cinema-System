package cinema.model;

import java.io.Serializable;
import java.util.ArrayList;

public class Booking implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String username;
    private int showId;
    private ArrayList<String> seats;
    private double total;
    private String paymentMethod;

    public Booking(int id, String username, int showId, ArrayList<String> seats,
                   double total, String paymentMethod) {
        this.id = id;
        this.username = username;
        this.showId = showId;
        this.seats = seats;
        this.total = total;
        this.paymentMethod = paymentMethod;
    }

    public int getId() { return id; }
    public String getUsername() { return username; }
    public int getShowId() { return showId; }
    public ArrayList<String> getSeats() { return seats; }
    public double getTotal() { return total; }
    public String getPaymentMethod() { return paymentMethod; }
}
