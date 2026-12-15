package cinema;

import cinema.io.DataPersistence;
import cinema.repository.DataStore;
import cinema.service.CinemaSystem;
import cinema.ui.gui.LoginForm;

import java.io.IOException;
import javax.swing.JFrame;
import javax.swing.JOptionPane;

// Starts the program with windows (GUI).
public class Main {
    public static void main(String[] args) {
        try {
            CinemaSystem system = new CinemaSystem(openData());
            LoginForm form = new LoginForm(system);
            form.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            form.setVisible(true);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, "Could not open the data file: " + e.getMessage());
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null, "The data file is not correct: " + e.getMessage());
        }
    }

    // Reads the binary file. In the first run there is no file, so we create the default data.
    public static DataStore openData() throws IOException, ClassNotFoundException {
        if (DataPersistence.fileExists()) {
            return DataPersistence.load();
        }
        DataStore ds = new DataStore();
        ds.seedDefaults();
        ds.save();
        return ds;
    }
}
