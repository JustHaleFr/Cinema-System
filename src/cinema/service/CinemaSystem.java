package cinema.service;

import cinema.network.ReservationServer;
import cinema.repository.DataStore;

import java.io.IOException;

// Composition: one object that contains the data and all the services.
// Every screen receives this object, so all of them share the same data.
public class CinemaSystem {
    private DataStore ds;
    private AuthService authService;
    private ShowService showService;
    private NotificationService notificationService;
    private BookingService bookingService;
    private ReportService reportService;
    private ReservationServer server;   // null until the manager starts it

    public CinemaSystem(DataStore ds) {
        this.ds = ds;
        authService = new AuthService(ds);
        showService = new ShowService(ds);
        notificationService = new NotificationService(ds);
        bookingService = new BookingService(ds, showService, notificationService);
        reportService = new ReportService(ds);
    }

    public DataStore getData() { return ds; }
    public AuthService getAuth() { return authService; }
    public ShowService getShows() { return showService; }
    public NotificationService getNotifications() { return notificationService; }
    public BookingService getBookings() { return bookingService; }
    public ReportService getReports() { return reportService; }

    public boolean isServerRunning() {
        return server != null;
    }

    // The server works in its own thread, so the program does not stop and wait.
    public void startServer() throws IOException {
        server = new ReservationServer(this);
        Thread t = new Thread(server);
        t.start();
    }
}
