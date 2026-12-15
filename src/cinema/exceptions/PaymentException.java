package cinema.exceptions;

// The payment was refused.
public class PaymentException extends BusinessException {
    private static final long serialVersionUID = 1L;

    public PaymentException() {
        super();
    }

    public PaymentException(String message) {
        super(message);
    }
}
