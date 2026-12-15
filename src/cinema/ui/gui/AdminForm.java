package cinema.ui.gui;

import cinema.exceptions.BusinessException;
import cinema.model.Role;
import cinema.model.User;
import cinema.service.CinemaSystem;

import java.awt.*;
import java.awt.event.*;
import java.io.IOException;
import javax.swing.*;

// The admin adds, updates and removes users.
public class AdminForm extends JFrame {
    private CinemaSystem system;
    private User user;
    private JTextField txtUsername;
    private JTextField txtPassword;
    private JComboBox<String> cboRole;
    private JTextArea txaUsers;
    private JButton btnAdd;
    private JButton btnUpdate;
    private JButton btnRemove;
    private JButton btnLogout;

    public AdminForm(CinemaSystem system, User user) {
        this.system = system;
        this.user = user;
        setTitle("Admin - " + user.getUsername());
        setSize(520, 460);
        setLocationRelativeTo(null);

        txtUsername = new JTextField();
        txtPassword = new JTextField();
        cboRole = new JComboBox<String>(new String[]{Role.CUSTOMER, Role.CASHIER, Role.MANAGER, Role.ADMIN});
        btnAdd = new JButton("Add User");
        btnUpdate = new JButton("Change Password");
        btnRemove = new JButton("Remove User");
        btnLogout = new JButton("Logout");

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));
        form.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        form.add(new JLabel("Username:"));
        form.add(txtUsername);
        form.add(new JLabel("Password:"));
        form.add(txtPassword);
        form.add(new JLabel("Role:"));
        form.add(cboRole);
        form.add(btnAdd);
        form.add(btnUpdate);
        form.add(btnRemove);
        form.add(btnLogout);

        txaUsers = new JTextArea(10, 30);
        txaUsers.setEditable(false);

        getContentPane().add(form, BorderLayout.NORTH);
        getContentPane().add(new JScrollPane(txaUsers), BorderLayout.CENTER);

        ButtonHandler handler = new ButtonHandler();
        btnAdd.addActionListener(handler);
        btnUpdate.addActionListener(handler);
        btnRemove.addActionListener(handler);
        btnLogout.addActionListener(handler);
        showUsers();
    }

    private class ButtonHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Object buttonPressed = e.getSource();
            if (buttonPressed.equals(btnLogout)) {
                LoginForm login = new LoginForm(system);
                login.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
                login.setVisible(true);
                setVisible(false);
                return;
            }
            changeUser(buttonPressed);
        }
    }

    private void changeUser(Object buttonPressed) {
        String username = txtUsername.getText().trim();
        String password = txtPassword.getText().trim();
        try {
            if (buttonPressed.equals(btnAdd)) {
                system.getAuth().addUser(username, password, (String) cboRole.getSelectedItem());
            }
            if (buttonPressed.equals(btnUpdate)) {
                system.getAuth().changePassword(username, password);
            }
            if (buttonPressed.equals(btnRemove)) {
                system.getAuth().removeUser(username, user);
            }
            showUsers();
            JOptionPane.showMessageDialog(this, "Done.");
        } catch (BusinessException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Could not save: " + e.getMessage());
        }
    }

    private void showUsers() {
        String text = "Users:\n";
        for (User u : system.getData().getUsers()) {
            text += u.toString() + "\n";
        }
        txaUsers.setText(text);
    }
}
