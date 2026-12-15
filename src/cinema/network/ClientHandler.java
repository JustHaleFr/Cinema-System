package cinema.network;

import cinema.exceptions.BusinessException;
import cinema.model.Booking;
import cinema.model.Notification;
import cinema.model.Show;
import cinema.model.User;
import cinema.payment.PaymentFactory;
import cinema.payment.PaymentStrategy;
import cinema.service.CinemaSystem;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

// Talks with one client. The parts of a message are separated by '@'.
// Example: RESERVE@1@3-4,3-5@CASH
// The answer is always one line. ';' means a new line on the client screen.
public class ClientHandler implements Runnable {
    private Socket socket;
    private CinemaSystem system;
    private User user;      // null until the client logs in

    public ClientHandler(Socket socket, CinemaSystem system) {
        this.socket = socket;
        this.system = system;
    }

    @Override
    public void run() {
        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            String line;
            while ((line = in.readLine()) != null) {
                out.println(answer(line));
            }
            in.close();
            out.close();
            socket.close();
        } catch (IOException e) {
            System.out.println("Client disconnected " + e);
        }
    }

    // Finds the answer of one message.
    private String answer(String line) {
        try {
            String[] p = line.split("@");
            String command = p[0];

            if (command.equals("LOGIN")) {
                user = system.getAuth().login(p[1], p[2]);
                return "Welcome " + user.toString();
            }
            if (user == null) {
                return "Error: login first";
            }
            if (command.equals("SHOWS")) {
                return showsLine();
            }
            if (command.equals("SEATS")) {
                return seatsLine(Integer.parseInt(p[1]));
            }
            if (command.equals("MESSAGES")) {
                return messagesLine();
            }
            if (command.equals("RESERVE")) {
                String card = "";
                String cvv = "";
                if (p.length > 5) {
                    card = p[4];
                    cvv = p[5];
                }
                PaymentStrategy payment = PaymentFactory.get(p[3], card, cvv);
                Booking b = system.getBookings().reserveAndPay(user.getUsername(),
                        Integer.parseInt(p[1]), system.getBookings().readSeats(p[2]), payment);
                return "Booked. Ticket T-" + b.getId() + ", Invoice I-" + b.getId()
                        + ", Total = " + String.format("%.2f", b.getTotal());
            }
            return "Error: unknown command";
        } catch (BusinessException e) {
            return "Error: " + e.getMessage();
        } catch (NumberFormatException e) {
            return "Error: write a correct number";
        } catch (ArrayIndexOutOfBoundsException e) {
            return "Error: some data is missing";
        } catch (IOException e) {
            return "Error: could not save the data";
        }
    }

    private String showsLine() {
        String text = "";
        for (Show s : system.getData().getShows()) {
            text += system.getShows().showText(s) + ";";
        }
        return text;
    }

    private String seatsLine(int showId) throws BusinessException {
        Show s = system.getData().getShow(showId);
        if (s == null) {
            throw new BusinessException("Show not found");
        }
        String text = "Free seats of show " + showId + ":;";
        for (int r = 1; r <= s.getRows(); r++) {
            for (int c = 1; c <= s.getCols(); c++) {
                String seat = r + "-" + c;
                if (s.isAvailable(seat)) {
                    text += seat + "  ";
                }
            }
            text += "(" + String.format("%.2f", s.getPrice(r + "-1")) + " each);";
        }
        return text;
    }

    private String messagesLine() {
        String text = "Your messages:;";
        for (Notification n : system.getNotifications().getMessages(user.getUsername())) {
            text += n.getMessage() + ";";
        }
        return text;
    }
}
