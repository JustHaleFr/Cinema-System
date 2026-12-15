package cinema;

import cinema.service.CinemaSystem;
import cinema.ui.console.ConsoleApp;

import java.io.IOException;

// Starts the same program in the console.
public class ConsoleMain {
    public static void main(String[] args) {
        try {
            CinemaSystem system = new CinemaSystem(Main.openData());
            ConsoleApp app = new ConsoleApp(system);
            app.start();
            System.exit(0); // also stops the server thread
        } catch (IOException e) {
            System.out.println("Could not open the data file: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            System.out.println("The data file is not correct: " + e.getMessage());
        }
    }
}
