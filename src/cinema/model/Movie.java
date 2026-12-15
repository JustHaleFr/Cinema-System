package cinema.model;

import java.io.Serializable;
import java.util.ArrayList;

public class Movie implements Serializable {
    private static final long serialVersionUID = 1L;

    private int id;
    private String title;
    private String genre;
    private int durationMinutes;
    private ArrayList<Integer> ratings = new ArrayList<Integer>();

    public Movie(int id, String title, String genre, int durationMinutes) {
        this.id = id;
        this.title = title;
        this.genre = genre;
        this.durationMinutes = durationMinutes;
    }

    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getGenre() { return genre; }
    public int getDurationMinutes() { return durationMinutes; }

    // Used when the manager updates the movie.
    public void update(String title, String genre, int durationMinutes) {
        this.title = title;
        this.genre = genre;
        this.durationMinutes = durationMinutes;
    }

    public void addRating(int stars) {
        ratings.add(stars);
    }

    public double getAverageRating() {
        if (ratings.size() == 0) {
            return 0.0;
        }
        int sum = 0;
        for (Integer r : ratings) {
            sum += r;
        }
        return (double) sum / ratings.size();
    }

    @Override
    public String toString() {
        return "Movie " + id + ": " + title + " | " + genre + " | " + durationMinutes
                + " min | Rating " + String.format("%.2f", getAverageRating());
    }
}
