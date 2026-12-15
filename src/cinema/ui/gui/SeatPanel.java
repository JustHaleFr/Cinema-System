package cinema.ui.gui;

import cinema.model.Show;

import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import javax.swing.*;

// Draws the seats of one show. Click a free seat to select it, click again to unselect it.
public class SeatPanel extends JPanel {
    private static final int START_X = 20;
    private static final int START_Y = 50;
    private static final int BOX_W = 52;
    private static final int BOX_H = 28;

    private static final Color BLACK = new Color(0, 0, 0);
    private static final Color GREEN = new Color(0, 220, 0);

    private Show show;      // null until the user chooses a show
    private ArrayList<String> selected = new ArrayList<String>();

    public SeatPanel() {
        setBackground(Color.WHITE);
        addMouseListener(new SeatWatcher());
    }

    public void setShow(Show show) {
        this.show = show;
        selected = new ArrayList<String>();
        repaint();
    }

    public ArrayList<String> getSelected() {
        return selected;
    }

    private boolean isSelected(String seat) {
        for (String s : selected) {
            if (s.equals(seat)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        g.setColor(BLACK);
        if (show == null) {
            g.drawString("Choose a show and press Show Seats.", START_X, 25);
            return;
        }
        g.drawString("Green = free, Red = sold, Yellow = your choice. The price is at the end of each row.",
                START_X, 25);

        for (int r = 1; r <= show.getRows(); r++) {
            int y = START_Y + (r - 1) * BOX_H;
            for (int c = 1; c <= show.getCols(); c++) {
                int x = START_X + (c - 1) * BOX_W;
                String seat = r + "-" + c;
                if (isSelected(seat)) {
                    g.setColor(Color.yellow);
                } else if (show.isAvailable(seat)) {
                    g.setColor(GREEN);
                } else {
                    g.setColor(Color.RED);
                }
                g.fillRect(x, y, BOX_W - 5, BOX_H - 5);
                g.setColor(BLACK);
                g.drawRect(x, y, BOX_W - 5, BOX_H - 5);
                g.drawString(seat, x + 6, y + 16);
            }
            g.drawString(String.format("%.2f", show.getPrice(r + "-1")),
                    START_X + show.getCols() * BOX_W + 5, y + 16);
        }
    }

    private class SeatWatcher extends MouseAdapter {
        @Override
        public void mouseClicked(MouseEvent e) {
            if (show == null || e.getX() < START_X || e.getY() < START_Y) {
                return;
            }
            // From the position of the click to the row and the column
            int c = (e.getX() - START_X) / BOX_W + 1;
            int r = (e.getY() - START_Y) / BOX_H + 1;
            String seat = r + "-" + c;
            if (show.seatExists(seat) && show.isAvailable(seat)) {
                // remove() returns false if the seat was not selected before
                if (!selected.remove(seat)) {
                    selected.add(seat);
                }
                repaint();
            }
        }
    }
}
