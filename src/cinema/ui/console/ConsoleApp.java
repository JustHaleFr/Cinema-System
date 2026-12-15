package cinema.ui.console;

import cinema.exceptions.BusinessException;
import cinema.model.Booking;
import cinema.model.Hall;
import cinema.model.Movie;
import cinema.model.Notification;
import cinema.model.Role;
import cinema.model.Show;
import cinema.model.User;
import cinema.payment.PaymentFactory;
import cinema.payment.PaymentStrategy;
import cinema.service.CinemaSystem;
import cinema.ui.gui.StatsFrame;

import java.io.IOException;
import java.util.Scanner;

// The console version of the program.
public class ConsoleApp {
    private CinemaSystem system;
    private Scanner sc = new Scanner(System.in);

    public ConsoleApp(CinemaSystem system) {
        this.system = system;
    }

    // Helpers for reading
    private String ask(String question) {
        System.out.print(question);
        return sc.nextLine().trim();
    }

    private int askNumber(String question) {
        return Integer.parseInt(ask(question));
    }

    public void start() {
        while (true) {
            System.out.println("\n=== CINEMA SYSTEM ===");
            System.out.println("1) Login");
            System.out.println("2) Register Customer");
            System.out.println("3) Start Reservation Server");
            System.out.println("0) Exit");
            String ch = ask("Choose: ");

            try {
                if (ch.equals("1")) {
                    login();
                } else if (ch.equals("2")) {
                    system.getAuth().registerCustomer(ask("New username: "), ask("Password: "));
                    System.out.println("Registered successfully.");
                } else if (ch.equals("3")) {
                    startServer();
                } else if (ch.equals("0")) {
                    System.out.println("Bye.");
                    return;
                } else {
                    System.out.println("Invalid choice.");
                }
            } catch (BusinessException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (IOException e) {
                System.out.println("File or network error: " + e.getMessage());
            }
        }
    }

    private void login() throws BusinessException {
        User user = system.getAuth().login(ask("Username: "), ask("Password: "));
        System.out.println("Welcome " + user.toString());

        if (user.getRole().equals(Role.ADMIN)) {
            adminMenu(user);
        } else if (user.getRole().equals(Role.MANAGER)) {
            managerMenu();
        } else {
            bookingMenu(user); // cashier and customer
        }
    }

    private void startServer() throws IOException {
        if (system.isServerRunning()) {
            System.out.println("Server already running.");
            return;
        }
        system.startServer();
        System.out.println("Server started.");
    }

    private void adminMenu(User user) {
        while (true) {
            System.out.println("\n--- ADMIN MENU ---");
            System.out.println("1) Add User");
            System.out.println("2) Change Password");
            System.out.println("3) Remove User");
            System.out.println("4) Show Users");
            System.out.println("0) Back");
            String ch = ask("Choose: ");

            try {
                if (ch.equals("1")) {
                    system.getAuth().addUser(ask("Username: "), ask("Password: "),
                            ask("Role (ADMIN/MANAGER/CASHIER/CUSTOMER): "));
                    System.out.println("User added.");
                } else if (ch.equals("2")) {
                    system.getAuth().changePassword(ask("Username: "), ask("New password: "));
                    System.out.println("Password changed.");
                } else if (ch.equals("3")) {
                    system.getAuth().removeUser(ask("Username to remove: "), user);
                    System.out.println("User removed.");
                } else if (ch.equals("4")) {
                    for (User u : system.getData().getUsers()) {
                        System.out.println(u.toString());
                    }
                } else if (ch.equals("0")) {
                    return;
                } else {
                    System.out.println("Invalid choice.");
                }
            } catch (BusinessException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (IOException e) {
                System.out.println("Could not save: " + e.getMessage());
            }
        }
    }

    private void managerMenu() {
        while (true) {
            System.out.println("\n--- MANAGER MENU ---");
            System.out.println("1) Add Movie");
            System.out.println("2) Update Movie");
            System.out.println("3) Remove Movie");
            System.out.println("4) Add Hall");
            System.out.println("5) Add Show");
            System.out.println("6) Remove Show");
            System.out.println("7) Reports");
            System.out.println("8) Open Statistics GUI");
            System.out.println("9) Send Message to User");
            System.out.println("0) Back");
            String ch = ask("Choose: ");

            try {
                if (ch.equals("1")) {
                    Movie m = system.getShows().addMovie(ask("Title: "), ask("Genre: "),
                            askNumber("Duration (min): "));
                    System.out.println("Movie added ID=" + m.getId());
                } else if (ch.equals("2")) {
                    System.out.println(system.getShows().listMovies());
                    system.getShows().updateMovie(askNumber("Movie ID: "), ask("New title: "),
                            ask("New genre: "), askNumber("New duration: "));
                    System.out.println("Movie updated.");
                } else if (ch.equals("3")) {
                    System.out.println(system.getShows().listMovies());
                    system.getShows().removeMovie(askNumber("Movie ID: "));
                    System.out.println("Movie removed.");
                } else if (ch.equals("4")) {
                    Hall h = system.getShows().addHall(ask("Hall name: "), askNumber("Rows: "),
                            askNumber("Cols: "));
                    System.out.println("Hall added ID=" + h.getId());
                } else if (ch.equals("5")) {
                    System.out.println(system.getShows().listMovies());
                    System.out.println(system.getShows().listHalls());
                    Show s = system.getShows().addShow(askNumber("Movie ID: "), askNumber("Hall ID: "),
                            ask("Date (example 30-12-2026): "), ask("Time (example 20:30): "));
                    System.out.println("Show added ID=" + s.getId());
                } else if (ch.equals("6")) {
                    System.out.println(system.getShows().listShows());
                    system.getShows().removeShow(askNumber("Show ID: "));
                    System.out.println("Show removed.");
                } else if (ch.equals("7")) {
                    System.out.println("\n--- REPORTS ---");
                    System.out.println(system.getReports().fullReport());
                    String date = ask("Revenue of which date (example 30-12-2026): ");
                    System.out.println("Revenue = "
                            + String.format("%.2f", system.getReports().revenueByDate(date)));
                } else if (ch.equals("8")) {
                    StatsFrame stats = new StatsFrame(system);
                    stats.setVisible(true);
                } else if (ch.equals("9")) {
                    system.getNotifications().send(ask("Username: "), ask("Message: "));
                    System.out.println("Message sent.");
                } else if (ch.equals("0")) {
                    return;
                } else {
                    System.out.println("Invalid choice.");
                }
            } catch (BusinessException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Please write a correct number.");
            } catch (IOException e) {
                System.out.println("Could not save: " + e.getMessage());
            }
        }
    }

    private void bookingMenu(User user) {
        while (true) {
            System.out.println("\n--- BOOKING MENU ---");
            System.out.println("1) Reserve Ticket");
            System.out.println("2) Rate Movie");
            System.out.println("3) My Tickets and Invoices");
            System.out.println("4) My Messages");
            System.out.println("0) Back");
            String ch = ask("Choose: ");

            try {
                if (ch.equals("1")) {
                    reserve(user);
                } else if (ch.equals("2")) {
                    System.out.println(system.getShows().listMovies());
                    system.getShows().rateMovie(askNumber("Movie ID: "), askNumber("Stars (1-5): "));
                    System.out.println("Rating saved.");
                } else if (ch.equals("3")) {
                    System.out.println(system.getBookings().myBookings(user.getUsername()));
                } else if (ch.equals("4")) {
                    for (Notification n : system.getNotifications().getMessages(user.getUsername())) {
                        System.out.println(n.getMessage());
                    }
                } else if (ch.equals("0")) {
                    return;
                } else {
                    System.out.println("Invalid choice.");
                }
            } catch (BusinessException e) {
                System.out.println("Error: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Please write a correct number.");
            } catch (IOException e) {
                System.out.println("Could not save: " + e.getMessage());
            }
        }
    }

    private void reserve(User user) throws BusinessException, IOException {
        System.out.println(system.getShows().listShows());
        int showId = askNumber("Show ID: ");
        printSeatGrid(showId);
        String seats = ask("Seat(s) (example 1-1,1-2): ");

        String method = ask("Payment method (CASH/VISA): ");
        String card = "";
        String cvv = "";
        if (method.equals("VISA")) {
            card = ask("Card 16 digits: ");
            cvv = ask("CVV 3 digits: ");
        }
        PaymentStrategy payment = PaymentFactory.get(method, card, cvv);
        Booking b = system.getBookings().reserveAndPay(user.getUsername(), showId,
                system.getBookings().readSeats(seats), payment);
        System.out.println("\n" + system.getData().getReceipt(b.getId()));
    }

    private void printSeatGrid(int showId) throws BusinessException {
        Show s = system.getData().getShow(showId);
        if (s == null) {
            throw new BusinessException("Show not found");
        }
        System.out.println("\nSeat Map (A=AVAILABLE, S=SOLD):");
        for (int r = 1; r <= s.getRows(); r++) {
            for (int c = 1; c <= s.getCols(); c++) {
                String seat = r + "-" + c;
                if (s.isAvailable(seat)) {
                    System.out.print(seat + "[A] ");
                } else {
                    System.out.print(seat + "[S] ");
                }
            }
            System.out.println("  price " + String.format("%.2f", s.getPrice(r + "-1")));
        }
    }
}
