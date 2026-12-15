package cinema.ui.gui;

import cinema.exceptions.BusinessException;
import cinema.model.Booking;
import cinema.model.Notification;
import cinema.model.Show;
import cinema.model.User;
import cinema.payment.PaymentFactory;
import cinema.payment.PaymentStrategy;
import cinema.service.CinemaSystem;

import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import java.util.ArrayList;
import javax.swing.*;

// The customer and the cashier book tickets here.
public class BookingForm extends JFrame {
    private CinemaSystem system;
    private User user;
    private ArrayList<Show> shows;      // the same order as the combo box
    private Show currentShow;

    private JComboBox<String> cboShows = new JComboBox<String>();
    private JComboBox<String> cboPayment = new JComboBox<String>(new String[]{"CASH", "VISA"});
    private JComboBox<String> cboStars = new JComboBox<String>(new String[]{"5", "4", "3", "2", "1"});
    private JTextField txtCard = new JTextField(16);
    private JTextField txtCvv = new JTextField(4);
    private SeatPanel seatPanel = new SeatPanel();

    private JButton btnSeats = new JButton("Show Seats");
    private JButton btnBook = new JButton("Book");
    private JButton btnTickets = new JButton("My Tickets and Invoices");
    private JButton btnMessages = new JButton("My Messages");
    private JButton btnRate = new JButton("Rate this Movie");
    private JButton btnLogout = new JButton("Logout");

    public BookingForm(CinemaSystem system, User user) {
        this.system = system;
        this.user = user;
        setTitle("Booking - " + user.toString());
        setSize(760, 520);
        setLocationRelativeTo(null);

        shows = system.getData().getShows();
        for (Show s : shows) {
            cboShows.addItem(system.getShows().showText(s));
        }

        JPanel top = new JPanel(new FlowLayout());
        top.add(cboShows);
        top.add(btnSeats);

        JPanel pay = new JPanel(new FlowLayout());
        pay.add(new JLabel("Payment:"));
        pay.add(cboPayment);
        pay.add(new JLabel("Card (16 digits):"));
        pay.add(txtCard);
        pay.add(new JLabel("CVV:"));
        pay.add(txtCvv);
        pay.add(btnBook);

        JPanel more = new JPanel(new FlowLayout());
        more.add(btnTickets);
        more.add(btnMessages);
        more.add(new JLabel("Stars:"));
        more.add(cboStars);
        more.add(btnRate);
        more.add(btnLogout);

        JPanel bottom = new JPanel(new GridLayout(2, 1));
        bottom.add(pay);
        bottom.add(more);

        getContentPane().add(top, BorderLayout.NORTH);
        getContentPane().add(seatPanel, BorderLayout.CENTER);
        getContentPane().add(bottom, BorderLayout.SOUTH);

        ButtonHandler handler = new ButtonHandler();
        btnSeats.addActionListener(handler);
        btnBook.addActionListener(handler);
        btnTickets.addActionListener(handler);
        btnMessages.addActionListener(handler);
        btnRate.addActionListener(handler);
        btnLogout.addActionListener(handler);
    }

    private class ButtonHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Object buttonPressed = e.getSource();
            if (buttonPressed.equals(btnSeats)) {
                showSeats();
            }
            if (buttonPressed.equals(btnBook)) {
                book();
            }
            if (buttonPressed.equals(btnTickets)) {
                showText(system.getBookings().myBookings(user.getUsername()), "My Tickets and Invoices");
            }
            if (buttonPressed.equals(btnMessages)) {
                showMessages();
            }
            if (buttonPressed.equals(btnRate)) {
                rate();
            }
            if (buttonPressed.equals(btnLogout)) {
                LoginForm login = new LoginForm(system);
                login.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                login.setVisible(true);
                setVisible(false);
            }
        }
    }

    // Finds the show that is selected in the combo box.
    private void showSeats() {
        for (Show s : shows) {
            if (system.getShows().showText(s).equals(cboShows.getSelectedItem())) {
                currentShow = s;
            }
        }
        seatPanel.setShow(currentShow);
    }

    private void book() {
        if (currentShow == null) {
            JOptionPane.showMessageDialog(this, "Choose a show first.");
            return;
        }
        try {
            PaymentStrategy payment = PaymentFactory.get((String) cboPayment.getSelectedItem(),
                    txtCard.getText().trim(), txtCvv.getText().trim());
            Booking b = system.getBookings().reserveAndPay(user.getUsername(), currentShow.getId(),
                    seatPanel.getSelected(), payment);
            showText(system.getData().getReceipt(b.getId()), "Booking is done");
            txtCard.setText("");
            txtCvv.setText("");
            seatPanel.setShow(currentShow);     // draw the seats again
        } catch (BusinessException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Booking failed", JOptionPane.ERROR_MESSAGE);
            seatPanel.repaint();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not save: " + e.getMessage());
        }
    }

    private void rate() {
        if (currentShow == null) {
            JOptionPane.showMessageDialog(this, "Choose a show first.");
            return;
        }
        try {
            int stars = Integer.parseInt((String) cboStars.getSelectedItem());
            system.getShows().rateMovie(currentShow.getMovieId(), stars);
            JOptionPane.showMessageDialog(this, "Thank you. Your rating is saved.");
        } catch (BusinessException e) {
            JOptionPane.showMessageDialog(this, e.getMessage());
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not save: " + e.getMessage());
        }
    }

    private void showMessages() {
        String text = "";
        for (Notification n : system.getNotifications().getMessages(user.getUsername())) {
            text += n.getMessage() + "\n";
        }
        if (text.isEmpty()) {
            text = "No messages.";
        }
        showText(text, "My Messages");
    }

    private void showText(String text, String title) {
        JTextArea area = new JTextArea(text, 15, 45);
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), title, JOptionPane.PLAIN_MESSAGE);
    }
}
