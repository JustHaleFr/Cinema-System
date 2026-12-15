package cinema.exceptions;

// The general exception of the system: a rule of the cinema was broken.
public class BusinessException extends Exception {
    private static final long serialVersionUID = 1L;

    public BusinessException() {
        super();
    }

    public BusinessException(String message) {
        super(message);
    }
}
