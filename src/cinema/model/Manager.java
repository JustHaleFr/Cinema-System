package cinema.model;

public class Manager extends User {
    private static final long serialVersionUID = 1L;

    public Manager(String username, String password) {
        super(username, password);
    }

    @Override
    public String getRole() {
        return Role.MANAGER;
    }
}
