package cinema.model;

public class Customer extends User {
    private static final long serialVersionUID = 1L;

    public Customer(String username, String password) {
        super(username, password);
    }

    @Override
    public String getRole() {
        return Role.CUSTOMER;
    }
}
