package cinema.ui.gui;

import cinema.exceptions.BusinessException;
import cinema.model.Role;
import cinema.model.User;
import cinema.service.CinemaSystem;

import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import javax.swing.*;

// The first window: login or register, then open the window of the role.
public class LoginForm extends JFrame {
    private CinemaSystem system;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnRegister;

    public LoginForm(CinemaSystem system) {
        this.system = system;
        setTitle("Cinema System - Login");
        setSize(380, 200);
        setLocationRelativeTo(null);

        txtUsername = new JTextField();
        txtPassword = new JPasswordField();
        btnLogin = new JButton("Login");
        btnRegister = new JButton("Register");

        JPanel panel = new JPanel(new GridLayout(3, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        panel.add(new JLabel("Username:"));
        panel.add(txtUsername);
        panel.add(new JLabel("Password:"));
        panel.add(txtPassword);
        panel.add(btnRegister);
        panel.add(btnLogin);
        getContentPane().add(panel);

        ButtonHandler handler = new ButtonHandler();
        btnLogin.addActionListener(handler);
        btnRegister.addActionListener(handler);
    }

    private class ButtonHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Object buttonPressed = e.getSource();
            if (buttonPressed.equals(btnLogin)) {
                login();
            }
            if (buttonPressed.equals(btnRegister)) {
                register();
            }
        }
    }

    private void login() {
        try {
            User user = system.getAuth().login(txtUsername.getText().trim(), txtPassword.getText().trim());
            openWindow(user);
            setVisible(false);
        } catch (BusinessException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Login", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void openWindow(User user) {
        JFrame window;
        if (user.getRole().equals(Role.ADMIN)) {
            window = new AdminForm(system, user);
        } else if (user.getRole().equals(Role.MANAGER)) {
            window = new ManagerForm(system, user);
        } else {
            window = new BookingForm(system, user); // cashier and customer
        }
        window.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        window.setVisible(true);
    }

    private void register() {
        try {
            system.getAuth().registerCustomer(txtUsername.getText().trim(), txtPassword.getText().trim());
            JOptionPane.showMessageDialog(this, "Registered successfully. You can login now.");
        } catch (BusinessException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Register", JOptionPane.ERROR_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not save: " + e.getMessage());
        }
    }
}
