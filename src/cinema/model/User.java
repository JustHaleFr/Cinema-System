package cinema.model;

import java.io.Serializable;

// Abstract class: we never create a "User", only an Admin, Manager, Cashier or Customer.
public abstract class User implements Serializable {
    private static final long serialVersionUID = 1L;

    private String username;
    private String password;

    public User(String username, String password) {
        this.username = username;
        this.password = password;
    }

    // Every subclass must say what its role is.
    public abstract String getRole();

    public String getUsername() { return username; }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean checkPassword(String input) {
        return password.equals(input);
    }

    @Override
    public String toString() {
        return username + " (" + getRole() + ")";
    }
}
