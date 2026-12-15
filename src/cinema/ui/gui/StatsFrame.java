package cinema.ui.gui;

import cinema.model.Movie;
import cinema.service.CinemaSystem;

import java.awt.*;
import java.util.ArrayList;
import javax.swing.*;

// Draws the statistics: one bar for each movie.
public class StatsFrame extends JFrame {
    private CinemaSystem system;

    public StatsFrame(CinemaSystem system) {
        this.system = system;
        setTitle("Cinema Statistics");
        setSize(700, 420);
        setLocationRelativeTo(null);
        getContentPane().add(new ChartPanel());
    }

    private class ChartPanel extends JPanel {
        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            ArrayList<Movie> movies = system.getData().getMovies();

            g.setFont(new Font("SansSerif", Font.BOLD, 14));
            g.drawString("Movie Sales (Seats Sold)", 20, 25);

            // The biggest number gets the tallest bar.
            int max = 1;
            for (Movie m : movies) {
                if (system.getReports().seatsSold(m.getId()) > max) {
                    max = system.getReports().seatsSold(m.getId());
                }
            }

            g.setFont(new Font("SansSerif", Font.PLAIN, 12));
            int x = 40;
            int bottom = 320;
            for (Movie m : movies) {
                int sold = system.getReports().seatsSold(m.getId());
                int h = 220 * sold / max;

                g.setColor(Color.BLUE);
                g.fillRect(x, bottom - h, 60, h);
                g.setColor(new Color(0, 0, 0));
                g.drawRect(x, bottom - h, 60, h);
                g.drawString("" + sold, x + 25, bottom - h - 5);
                g.drawString(m.getTitle(), x, bottom + 20);
                x += 130;
            }
            g.drawLine(20, bottom, x, bottom);
        }
    }
}
