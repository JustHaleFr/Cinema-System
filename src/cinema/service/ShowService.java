package cinema.service;

import cinema.exceptions.BusinessException;
import cinema.model.*;
import cinema.repository.DataStore;

import java.io.IOException;

// The operations of the manager on movies, halls and shows.
public class ShowService {
    public static final int MAX_ROWS = 10;
    public static final int MAX_COLS = 12;

    private DataStore ds;

    public ShowService(DataStore ds) {
        this.ds = ds;
    }

    // ---------- Movies ----------
    public synchronized Movie addMovie(String title, String genre, int duration)
            throws BusinessException, IOException {
        checkMovie(title, genre, duration);
        Movie m = ds.addMovie(title, genre, duration);
        ds.save();
        return m;
    }

    public synchronized void updateMovie(int id, String title, String genre, int duration)
            throws BusinessException, IOException {
        findMovie(id);
        checkMovie(title, genre, duration);
        ds.updateMovie(id, title, genre, duration);
        ds.save();
    }

    public synchronized void removeMovie(int id) throws BusinessException, IOException {
        findMovie(id);
        for (Show s : ds.getShows()) {
            if (s.getMovieId() == id) {
                throw new BusinessException("This movie has shows. Remove the shows first");
            }
        }
        ds.removeMovie(id);
        ds.save();
    }

    public synchronized void rateMovie(int id, int stars) throws BusinessException, IOException {
        findMovie(id);
        if (stars < 1 || stars > 5) {
            throw new BusinessException("Stars must be from 1 to 5");
        }
        ds.rateMovie(id, stars);
        ds.save();
    }

    // ---------- Halls ----------
    public synchronized Hall addHall(String name, int rows, int cols) throws BusinessException, IOException {
        if (name.isEmpty()) {
            throw new BusinessException("Hall name cannot be empty");
        }
        if (rows < 1 || rows > MAX_ROWS || cols < 1 || cols > MAX_COLS) {
            throw new BusinessException("Rows must be 1 to " + MAX_ROWS + " and columns 1 to " + MAX_COLS);
        }
        Hall h = ds.addHall(name, rows, cols);
        ds.save();
        return h;
    }

    // ---------- Shows ----------
    // date example: 30-12-2026, time example: 20:30
    public synchronized Show addShow(int movieId, int hallId, String date, String time)
            throws BusinessException, IOException {
        findMovie(movieId);
        if (ds.getHall(hallId) == null) {
            throw new BusinessException("Hall not found");
        }
        checkDate(date);

        String[] t = time.split(":");
        if (t.length != 2) {
            throw new BusinessException("Time must be like 20:30");
        }
        int hour = Integer.parseInt(t[0]);
        int minute = Integer.parseInt(t[1]);
        if (hour < 0 || hour > 23 || minute < 0 || minute > 59) {
            throw new BusinessException("Time must be like 20:30");
        }

        // One hall cannot have two shows in the same hour.
        for (Show s : ds.getShows()) {
            if (s.getHall().getId() == hallId && s.getDate().equals(date) && s.getHour() == hour) {
                throw new BusinessException("This hall already has a show at that time");
            }
        }
        Show s = ds.addShow(movieId, hallId, date, hour, minute);
        ds.save();
        return s;
    }

    public synchronized void removeShow(int id) throws BusinessException, IOException {
        Show s = ds.getShow(id);
        if (s == null) {
            throw new BusinessException("Show not found");
        }
        if (s.countSoldSeats() > 0) {
            throw new BusinessException("This show has sold tickets, it cannot be removed");
        }
        ds.removeShow(id);
        ds.save();
    }

    // ---------- Text for the screens ----------
    public String showText(Show s) {
        return "Show " + s.getId() + ": " + ds.getMovie(s.getMovieId()).getTitle()
                + " | " + s.getHall().getName() + " | " + s.getShowTime();
    }

    public String listMovies() {
        String text = "";
        for (Movie m : ds.getMovies()) {
            text += m.toString() + "\n";
        }
        return text;
    }

    public String listHalls() {
        String text = "";
        for (Hall h : ds.getHalls()) {
            text += h.toString() + "\n";
        }
        return text;
    }

    public String listShows() {
        String text = "";
        for (Show s : ds.getShows()) {
            text += showText(s) + "\n";
        }
        return text;
    }

    // ---------- Helpers ----------
    private Movie findMovie(int id) throws BusinessException {
        Movie m = ds.getMovie(id);
        if (m == null) {
            throw new BusinessException("Movie not found");
        }
        return m;
    }

    private void checkMovie(String title, String genre, int duration) throws BusinessException {
        if (title.isEmpty() || genre.isEmpty()) {
            throw new BusinessException("Title and genre cannot be empty");
        }
        if (duration <= 0) {
            throw new BusinessException("Duration must be more than 0");
        }
    }

    private void checkDate(String date) throws BusinessException {
        String[] d = date.split("-");
        if (date.length() != 10 || d.length != 3 || d[0].length() != 2 || d[1].length() != 2) {
            throw new BusinessException("Date must be like 30-12-2026");
        }
        int day = Integer.parseInt(d[0]);
        int month = Integer.parseInt(d[1]);
        int year = Integer.parseInt(d[2]);
        if (day < 1 || day > 31 || month < 1 || month > 12 || year < 2026) {
            throw new BusinessException("Date must be like 30-12-2026");
        }
    }
}
