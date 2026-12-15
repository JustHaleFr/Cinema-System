package cinema.repository;

import cinema.io.DataPersistence;
import cinema.model.*;

import java.io.IOException;
import java.io.Serializable;
import java.util.ArrayList;
import java.util.HashMap;

// Holds all the data of the cinema.
// Many threads (remote clients) use it at the same time, so every method is synchronized.
public class DataStore implements Serializable {
    private static final long serialVersionUID = 1L;

    private HashMap<String, User> users = new HashMap<String, User>();
    private HashMap<Integer, Movie> movies = new HashMap<Integer, Movie>();
    private HashMap<Integer, Hall> halls = new HashMap<Integer, Hall>();
    private HashMap<Integer, Show> shows = new HashMap<Integer, Show>();
    private ArrayList<Booking> bookings = new ArrayList<Booking>();
    private ArrayList<Ticket> tickets = new ArrayList<Ticket>();
    private ArrayList<Invoice> invoices = new ArrayList<Invoice>();
    private ArrayList<Notification> notifications = new ArrayList<Notification>();

    private int nextMovieId = 1;
    private int nextHallId = 1;
    private int nextShowId = 1;
    private int nextBookingId = 1;

    // ---------- Users ----------
    public synchronized User getUser(String username) {
        return users.get(username);     // null if not found
    }

    public synchronized void addUser(User user) {
        users.put(user.getUsername(), user);
    }

    public synchronized void removeUser(String username) {
        users.remove(username);
    }

    public synchronized ArrayList<User> getUsers() {
        ArrayList<User> list = new ArrayList<User>();
        for (String name : users.keySet()) {
            list.add(users.get(name));
        }
        return list;
    }

    // ---------- Movies ----------
    public synchronized Movie getMovie(int id) {
        return movies.get(id);
    }

    public synchronized Movie addMovie(String title, String genre, int duration) {
        Movie m = new Movie(nextMovieId, title, genre, duration);
        movies.put(nextMovieId, m);
        nextMovieId++;
        return m;
    }

    public synchronized void updateMovie(int id, String title, String genre, int duration) {
        movies.get(id).update(title, genre, duration);
    }

    public synchronized void rateMovie(int id, int stars) {
        movies.get(id).addRating(stars);
    }

    public synchronized void removeMovie(int id) {
        movies.remove(id);
    }

    // Going from 1 to the last id keeps the movies in order.
    public synchronized ArrayList<Movie> getMovies() {
        ArrayList<Movie> list = new ArrayList<Movie>();
        for (int id = 1; id < nextMovieId; id++) {
            if (movies.get(id) != null) {
                list.add(movies.get(id));
            }
        }
        return list;
    }

    // ---------- Halls ----------
    public synchronized Hall getHall(int id) {
        return halls.get(id);
    }

    public synchronized Hall addHall(String name, int rows, int cols) {
        Hall h = new Hall(nextHallId, name, rows, cols);
        halls.put(nextHallId, h);
        nextHallId++;
        return h;
    }

    public synchronized ArrayList<Hall> getHalls() {
        ArrayList<Hall> list = new ArrayList<Hall>();
        for (int id = 1; id < nextHallId; id++) {
            if (halls.get(id) != null) {
                list.add(halls.get(id));
            }
        }
        return list;
    }

    // ---------- Shows ----------
    public synchronized Show getShow(int id) {
        return shows.get(id);
    }

    public synchronized Show addShow(int movieId, int hallId, String date, int hour, int minute) {
        Show s = new Show(nextShowId, movieId, halls.get(hallId), date, hour, minute);
        shows.put(nextShowId, s);
        nextShowId++;
        return s;
    }

    public synchronized void removeShow(int id) {
        shows.remove(id);
    }

    public synchronized ArrayList<Show> getShows() {
        ArrayList<Show> list = new ArrayList<Show>();
        for (int id = 1; id < nextShowId; id++) {
            if (shows.get(id) != null) {
                list.add(shows.get(id));
            }
        }
        return list;
    }

    // ---------- Bookings, tickets and invoices ----------
    // Marks the seats as sold and stores the booking with its ticket and invoice.
    public synchronized Booking addBooking(String username, Show show, ArrayList<String> seats,
                                           double total, String method, String showText) {
        for (String seat : seats) {
            show.sellSeat(seat);
        }
        Booking b = new Booking(nextBookingId, username, show.getId(), seats, total, method);
        nextBookingId++;
        bookings.add(b);
        tickets.add(new Ticket(b, showText));
        invoices.add(new Invoice(b));
        return b;
    }

    public synchronized ArrayList<Booking> getBookings() {
        ArrayList<Booking> list = new ArrayList<Booking>();
        for (Booking b : bookings) {
            list.add(b);
        }
        return list;
    }

    // The ticket and the invoice of one booking, as text.
    public synchronized String getReceipt(int bookingId) {
        String text = "";
        for (Ticket t : tickets) {
            if (t.getBooking().getId() == bookingId) {
                text += t.toString() + "\n";
            }
        }
        for (Invoice i : invoices) {
            if (i.getBooking().getId() == bookingId) {
                text += i.toString();
            }
        }
        return text;
    }

    // ---------- Notifications ----------
    public synchronized void addNotification(Notification n) {
        notifications.add(n);
    }

    public synchronized ArrayList<Notification> getNotifications(String username) {
        ArrayList<Notification> list = new ArrayList<Notification>();
        for (Notification n : notifications) {
            if (n.getUsername().equals(username)) {
                list.add(n);
            }
        }
        return list;
    }

    // ---------- File ----------
    public synchronized void save() throws IOException {
        DataPersistence.save(this);
    }

    // The data of the first run.
    public synchronized void seedDefaults() {
        addUser(new Admin("admin", "1234"));
        addUser(new Manager("manager", "1234"));
        addUser(new Cashier("cashier", "1234"));
        addUser(new Customer("customer", "1234"));

        addMovie("Inception", "Sci-Fi", 148);
        addMovie("The Dark Knight", "Action", 152);

        addHall("Hall A", 8, 10);
        addHall("Hall B", 6, 8);

        addShow(1, 1, "30-12-2026", 17, 0);
        addShow(2, 2, "30-12-2026", 20, 30);
    }
}
