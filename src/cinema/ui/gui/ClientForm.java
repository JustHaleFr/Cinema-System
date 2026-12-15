package cinema.ui.gui;

import cinema.network.ReservationClient;

import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import javax.swing.*;

// The remote customer: books from another machine through the server.
public class ClientForm extends JFrame {
    private ReservationClient client;       // null until we connect

    private JTextField txtServer = new JTextField("127.0.0.1");
    private JTextField txtUsername = new JTextField();
    private JPasswordField txtPassword = new JPasswordField();
    private JTextField txtShowId = new JTextField();
    private JTextField txtSeats = new JTextField();
    private JComboBox<String> cboPayment = new JComboBox<String>(new String[]{"CASH", "VISA"});
    private JTextField txtCard = new JTextField();
    private JTextField txtCvv = new JTextField();

    private JButton btnLogin = new JButton("Connect and Login");
    private JButton btnShows = new JButton("Shows");
    private JButton btnSeats = new JButton("Free Seats");
    private JButton btnReserve = new JButton("Reserve");
    private JButton btnMessages = new JButton("My Messages");
    private JTextArea txaOutput = new JTextArea(14, 50);

    public ClientForm() {
        setTitle("Cinema Remote Client");
        setSize(820, 560);
        setLocationRelativeTo(null);

        JPanel fields = new JPanel(new GridLayout(8, 2, 5, 5));
        fields.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        fields.add(new JLabel("Server IP:"));
        fields.add(txtServer);
        fields.add(new JLabel("Username:"));
        fields.add(txtUsername);
        fields.add(new JLabel("Password:"));
        fields.add(txtPassword);
        fields.add(new JLabel("Show ID:"));
        fields.add(txtShowId);
        fields.add(new JLabel("Seats (example: 1-1,1-2):"));
        fields.add(txtSeats);
        fields.add(new JLabel("Payment:"));
        fields.add(cboPayment);
        fields.add(new JLabel("Card (16 digits):"));
        fields.add(txtCard);
        fields.add(new JLabel("CVV:"));
        fields.add(txtCvv);

        JPanel buttons = new JPanel(new FlowLayout());
        buttons.add(btnLogin);
        buttons.add(btnShows);
        buttons.add(btnSeats);
        buttons.add(btnReserve);
        buttons.add(btnMessages);

        txaOutput.setEditable(false);
        getContentPane().add(fields, BorderLayout.NORTH);
        getContentPane().add(new JScrollPane(txaOutput), BorderLayout.CENTER);
        getContentPane().add(buttons, BorderLayout.SOUTH);

        ButtonHandler handler = new ButtonHandler();
        btnLogin.addActionListener(handler);
        btnShows.addActionListener(handler);
        btnSeats.addActionListener(handler);
        btnReserve.addActionListener(handler);
        btnMessages.addActionListener(handler);
    }

    private class ButtonHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Object buttonPressed = e.getSource();
            try {
                if (buttonPressed.equals(btnLogin)) {
                    if (client != null) {
                        client.close();
                    }
                    client = new ReservationClient(txtServer.getText().trim());
                    send("LOGIN@" + txtUsername.getText().trim() + "@" + txtPassword.getText().trim());
                }
                if (buttonPressed.equals(btnShows)) {
                    send("SHOWS");
                }
                if (buttonPressed.equals(btnSeats)) {
                    send("SEATS@" + txtShowId.getText().trim());
                }
                if (buttonPressed.equals(btnReserve)) {
                    send("RESERVE@" + txtShowId.getText().trim() + "@" + txtSeats.getText().trim() + "@"
                            + cboPayment.getSelectedItem() + "@" + txtCard.getText().trim() + "@"
                            + txtCvv.getText().trim());
                }
                if (buttonPressed.equals(btnMessages)) {
                    send("MESSAGES");
                }
            } catch (IOException ex) {
                client = null;
                txaOutput.setText("Trouble contacting the server: " + ex.getMessage()
                        + "\nThe manager must start the server first.");
            }
        }
    }

    // Sends one message and shows the answer. ';' in the answer means a new line.
    private void send(String message) throws IOException {
        if (client == null) {
            txaOutput.setText("Connect and login first.");
            return;
        }
        String[] lines = client.send(message).split(";");
        String text = "";
        for (int i = 0; i < lines.length; i++) {
            text += lines[i] + "\n";
        }
        txaOutput.setText(text);
    }
}
