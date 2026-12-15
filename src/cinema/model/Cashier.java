package cinema.model;

public class Cashier extends User {
    private static final long serialVersionUID = 1L;

    public Cashier(String username, String password) {
        super(username, password);
    }

    @Override
    public String getRole() {
        return Role.CASHIER;
    }
}
