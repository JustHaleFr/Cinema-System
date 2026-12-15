package cinema.service;

import cinema.exceptions.BusinessException;
import cinema.model.*;
import cinema.repository.DataStore;

import java.io.IOException;

// Login, register, and the user operations of the admin.
public class AuthService {
    private DataStore ds;

    public AuthService(DataStore ds) {
        this.ds = ds;
    }

    public User login(String username, String password) throws BusinessException {
        User u = ds.getUser(username);
        if (u == null || !u.checkPassword(password)) {
            throw new BusinessException("Invalid username/password");
        }
        return u;
    }

    public void registerCustomer(String username, String password) throws BusinessException, IOException {
        addUser(username, password, Role.CUSTOMER);
    }

    public synchronized void addUser(String username, String password, String role)
            throws BusinessException, IOException {
        checkText(username);
        checkText(password);
        if (ds.getUser(username) != null) {
            throw new BusinessException("Username already exists");
        }

        User user;
        if (role.equals(Role.ADMIN)) {
            user = new Admin(username, password);
        } else if (role.equals(Role.MANAGER)) {
            user = new Manager(username, password);
        } else if (role.equals(Role.CASHIER)) {
            user = new Cashier(username, password);
        } else if (role.equals(Role.CUSTOMER)) {
            user = new Customer(username, password);
        } else {
            throw new BusinessException("Invalid role");
        }
        ds.addUser(user);
        ds.save();
    }

    public synchronized void changePassword(String username, String newPassword)
            throws BusinessException, IOException {
        checkText(newPassword);
        User u = ds.getUser(username);
        if (u == null) {
            throw new BusinessException("User not found");
        }
        u.setPassword(newPassword);
        ds.save();
    }

    // The admin cannot remove the account that is logged in now.
    public synchronized void removeUser(String username, User loggedIn)
            throws BusinessException, IOException {
        if (ds.getUser(username) == null) {
            throw new BusinessException("User not found");
        }
        if (username.equals(loggedIn.getUsername())) {
            throw new BusinessException("You cannot remove yourself");
        }
        ds.removeUser(username);
        ds.save();
    }

    // '@' is the separator of the network messages, so it is not allowed here.
    private void checkText(String text) throws BusinessException {
        if (text.isEmpty()) {
            throw new BusinessException("Username and password cannot be empty");
        }
        if (text.indexOf("@") != -1) {
            throw new BusinessException("The symbol @ is not allowed");
        }
    }
}
