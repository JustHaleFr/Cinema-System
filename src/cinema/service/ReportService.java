package cinema.service;

import cinema.model.Booking;
import cinema.model.Movie;
import cinema.model.Show;
import cinema.repository.DataStore;

public class ReportService {
    private DataStore ds;

    public ReportService(DataStore ds) {
        this.ds = ds;
    }

    // Number of sold seats of one movie in all its shows.
    public int seatsSold(int movieId) {
        int count = 0;
        for (Show s : ds.getShows()) {
            if (s.getMovieId() == movieId) {
                count += s.countSoldSeats();
            }
        }
        return count;
    }

    public String bestSellingMovie() {
        String best = "No sales yet";
        int bestCount = 0;
        for (Movie m : ds.getMovies()) {
            if (seatsSold(m.getId()) > bestCount) {
                bestCount = seatsSold(m.getId());
                best = m.getTitle() + " (" + bestCount + " seats sold)";
            }
        }
        return best;
    }

    public String bestRatedMovie() {
        String best = "No ratings yet";
        double bestRating = 0;
        for (Movie m : ds.getMovies()) {
            if (m.getAverageRating() > bestRating) {
                bestRating = m.getAverageRating();
                best = m.getTitle() + " (" + String.format("%.2f", bestRating) + " stars)";
            }
        }
        return best;
    }

    public double totalRevenue() {
        double sum = 0;
        for (Booking b : ds.getBookings()) {
            sum += b.getTotal();
        }
        return sum;
    }

    // Money of all the shows of one day.
    public double revenueByDate(String date) {
        double sum = 0;
        for (Booking b : ds.getBookings()) {
            if (ds.getShow(b.getShowId()).getDate().equals(date)) {
                sum += b.getTotal();
            }
        }
        return sum;
    }

    public double occupancyPercent(Show s) {
        int total = s.getRows() * s.getCols();
        return 100.0 * s.countSoldSeats() / total;
    }

    public String fullReport() {
        String text = "Best selling movie: " + bestSellingMovie() + "\n";
        text += "Best rated movie: " + bestRatedMovie() + "\n";
        text += "Total revenue: " + String.format("%.2f", totalRevenue()) + "\n";
        for (Show s : ds.getShows()) {
            text += "Show " + s.getId() + " (" + ds.getMovie(s.getMovieId()).getTitle() + ", "
                    + s.getShowTime() + ") occupancy = "
                    + String.format("%.2f", occupancyPercent(s)) + " %\n";
        }
        return text;
    }
}
