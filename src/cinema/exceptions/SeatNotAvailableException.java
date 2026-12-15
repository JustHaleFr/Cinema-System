package cinema.exceptions;

// The seat is already sold, or it does not exist.
public class SeatNotAvailableException extends BusinessException {
    private static final long serialVersionUID = 1L;

    public SeatNotAvailableException() {
        super();
    }

    public SeatNotAvailableException(String message) {
        super(message);
    }
}
