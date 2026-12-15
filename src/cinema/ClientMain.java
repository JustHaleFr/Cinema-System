package cinema;

import cinema.ui.gui.ClientForm;

import javax.swing.JFrame;

// Starts the remote client. Run it on another computer (or the same one)
// after the manager starts the server.
public class ClientMain {
    public static void main(String[] args) {
        ClientForm form = new ClientForm();
        form.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        form.setVisible(true);
    }
}
