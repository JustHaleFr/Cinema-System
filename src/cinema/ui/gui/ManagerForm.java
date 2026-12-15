package cinema.ui.gui;

import cinema.exceptions.BusinessException;
import cinema.model.User;
import cinema.service.CinemaSystem;

import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import javax.swing.*;

// The manager controls movies, halls and shows, sees the reports,
// sends messages and starts the server.
public class ManagerForm extends JFrame {
    private CinemaSystem system;

    private JTextField txtMovieId = new JTextField();
    private JTextField txtTitle = new JTextField();
    private JTextField txtGenre = new JTextField();
    private JTextField txtDuration = new JTextField();
    private JTextField txtHallName = new JTextField();
    private JTextField txtRows = new JTextField();
    private JTextField txtCols = new JTextField();
    private JTextField txtShowId = new JTextField();
    private JTextField txtHallId = new JTextField();
    private JTextField txtDate = new JTextField("30-12-2026");
    private JTextField txtTime = new JTextField("20:30");
    private JTextField txtReceiver = new JTextField();
    private JTextField txtMessage = new JTextField();

    private JButton btnAddMovie = new JButton("Add Movie");
    private JButton btnUpdateMovie = new JButton("Update Movie");
    private JButton btnRemoveMovie = new JButton("Remove Movie");
    private JButton btnAddHall = new JButton("Add Hall");
    private JButton btnAddShow = new JButton("Add Show");
    private JButton btnRemoveShow = new JButton("Remove Show");
    private JButton btnSend = new JButton("Send Message");
    private JButton btnList = new JButton("Show All");
    private JButton btnReports = new JButton("Reports");
    private JButton btnDay = new JButton("Revenue of Date");
    private JButton btnStatistics = new JButton("Statistics");
    private JButton btnServer = new JButton("Start Server");
    private JButton btnLogout = new JButton("Logout");

    private JTextArea txaOutput = new JTextArea(12, 40);

    public ManagerForm(CinemaSystem system, User user) {
        this.system = system;
        setTitle("Manager - " + user.getUsername());
        setSize(980, 620);
        setLocationRelativeTo(null);

        // Left: the text fields
        JPanel fields = new JPanel(new GridLayout(13, 2, 5, 5));
        fields.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        addField(fields, "Movie ID:", txtMovieId);
        addField(fields, "Title:", txtTitle);
        addField(fields, "Genre:", txtGenre);
        addField(fields, "Duration (min):", txtDuration);
        addField(fields, "Hall name:", txtHallName);
        addField(fields, "Hall rows:", txtRows);
        addField(fields, "Hall columns:", txtCols);
        addField(fields, "Show ID (to remove):", txtShowId);
        addField(fields, "Hall ID of the show:", txtHallId);
        addField(fields, "Date of the show:", txtDate);
        addField(fields, "Time of the show:", txtTime);
        addField(fields, "Message to user:", txtReceiver);
        addField(fields, "Message:", txtMessage);

        // Bottom: the buttons
        JPanel buttons = new JPanel(new GridLayout(3, 5, 5, 5));
        buttons.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        JButton[] all = {btnAddMovie, btnUpdateMovie, btnRemoveMovie, btnAddHall, btnAddShow,
            btnRemoveShow, btnSend, btnList, btnReports, btnDay, btnStatistics, btnServer, btnLogout};
        ButtonHandler handler = new ButtonHandler();
        for (int i = 0; i < all.length; i++) {
            all[i].addActionListener(handler);
            buttons.add(all[i]);
        }

        txaOutput.setEditable(false);
        getContentPane().add(fields, BorderLayout.WEST);
        getContentPane().add(new JScrollPane(txaOutput), BorderLayout.CENTER);
        getContentPane().add(buttons, BorderLayout.SOUTH);
        showAll();
    }

    private void addField(JPanel panel, String text, JTextField field) {
        panel.add(new JLabel(text));
        panel.add(field);
    }

    private class ButtonHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Object buttonPressed = e.getSource();
            if (buttonPressed.equals(btnList)) {
                showAll();
            } else if (buttonPressed.equals(btnReports)) {
                txaOutput.setText(system.getReports().fullReport());
            } else if (buttonPressed.equals(btnDay)) {
                String date = txtDate.getText().trim();
                txaOutput.setText("Revenue of the shows on " + date + " = "
                        + String.format("%.2f", system.getReports().revenueByDate(date)));
            } else if (buttonPressed.equals(btnStatistics)) {
                StatsFrame stats = new StatsFrame(system);
                stats.setVisible(true);
            } else if (buttonPressed.equals(btnServer)) {
                startServer();
            } else if (buttonPressed.equals(btnLogout)) {
                LoginForm login = new LoginForm(system);
                login.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                login.setVisible(true);
                setVisible(false);
            } else {
                changeData(buttonPressed);
            }
        }
    }

    // The buttons that add, update, remove or send.
    private void changeData(Object buttonPressed) {
        try {
            if (buttonPressed.equals(btnAddMovie)) {
                system.getShows().addMovie(txtTitle.getText().trim(), txtGenre.getText().trim(),
                        number(txtDuration));
            }
            if (buttonPressed.equals(btnUpdateMovie)) {
                system.getShows().updateMovie(number(txtMovieId), txtTitle.getText().trim(),
                        txtGenre.getText().trim(), number(txtDuration));
            }
            if (buttonPressed.equals(btnRemoveMovie)) {
                system.getShows().removeMovie(number(txtMovieId));
            }
            if (buttonPressed.equals(btnAddHall)) {
                system.getShows().addHall(txtHallName.getText().trim(), number(txtRows), number(txtCols));
            }
            if (buttonPressed.equals(btnAddShow)) {
                system.getShows().addShow(number(txtMovieId), number(txtHallId),
                        txtDate.getText().trim(), txtTime.getText().trim());
            }
            if (buttonPressed.equals(btnRemoveShow)) {
                system.getShows().removeShow(number(txtShowId));
            }
            if (buttonPressed.equals(btnSend)) {
                system.getNotifications().send(txtReceiver.getText().trim(), txtMessage.getText().trim());
            }
            showAll();
            JOptionPane.showMessageDialog(this, "Done.");
        } catch (BusinessException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please write a correct number.", "Error",
                    JOptionPane.ERROR_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not save: " + e.getMessage());
        }
    }

    private int number(JTextField field) {
        return Integer.parseInt(field.getText().trim());
    }

    private void showAll() {
        txaOutput.setText(system.getShows().listMovies() + "\n" + system.getShows().listHalls() + "\n"
                + system.getShows().listShows());
    }

    private void startServer() {
        if (system.isServerRunning()) {
            JOptionPane.showMessageDialog(this, "The server is already running.");
            return;
        }
        try {
            system.startServer();
            JOptionPane.showMessageDialog(this, "The server is running. Clients can connect now.");
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not start the server: " + e.getMessage());
        }
    }
}
