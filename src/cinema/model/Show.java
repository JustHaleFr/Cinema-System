package cinema.model;

import java.io.Serializable;
import java.util.HashMap;

public class Show implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private int movieId;
    private Hall hall;          // aggregation: a show has a hall
    private String date;        // example: 30-12-2026
    private int hour;
    private int minute;
    private HashMap<String, String> seatStatus = new HashMap<String, String>();
    private HashMap<String, Double> seatPrice = new HashMap<String, Double>();

    public Show(int id, int movieId, Hall hall, String date, int hour, int minute) {
        this.id = id;
        this.movieId = movieId;
        this.hall = hall;
        this.date = date;
        this.hour = hour;
        this.minute = minute;

        for (int r = 1; r <= hall.getRows(); r++) {
            for (int c = 1; c <= hall.getCols(); c++) {
                String key = r + "-" + c;
                seatStatus.put(key, SeatStatus.AVAILABLE);
                seatPrice.put(key, calcPrice(r));
            }
        }
    }

    // The price depends on the place (row) and the time of the show.
    private double calcPrice(int row) {
        double base;
        if (row <= 2) {
            base = 220;         // VIP
        } else if (row <= 4) {
            base = 160;         // Premium
        } else {
            base = 110;         // Regular
        }
        if (hour >= 18) {
            base = base * 1.20; // evening show
        }
        return base;
    }

    public int getId() { return id; }
    public int getMovieId() { return movieId; }
    public Hall getHall() { return hall; }
    public String getDate() { return date; }
    public int getHour() { return hour; }
    public int getRows() { return hall.getRows(); }
    public int getCols() { return hall.getCols(); }

    public String getShowTime() {
        String min = "" + minute;
        if (minute < 10) {
            min = "0" + minute;
        }
        return date + " " + hour + ":" + min;
    }

    // get() returns null when the key is not in the HashMap.
    public boolean seatExists(String seat) {
        return seatStatus.get(seat) != null;
    }

    public boolean isAvailable(String seat) {
        return SeatStatus.AVAILABLE.equals(seatStatus.get(seat));
    }

    public double getPrice(String seat) {
        return seatPrice.get(seat);
    }

    public void sellSeat(String seat) {
        seatStatus.put(seat, SeatStatus.SOLD);
    }

    public int countSoldSeats() {
        int sold = 0;
        for (String seat : seatStatus.keySet()) {
            if (!isAvailable(seat)) {
                sold++;
            }
        }
        return sold;
    }
}
