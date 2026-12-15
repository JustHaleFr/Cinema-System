package cinema.payment;

import cinema.exceptions.PaymentException;

// Creates the payment object that matches the name of the method.
public class PaymentFactory {
    public static PaymentStrategy get(String method, String card, String cvv) throws PaymentException {
        if (method.equals("CASH")) {
            return new CashPayment();
        }
        if (method.equals("VISA")) {
            return new VisaPayment(card, cvv);
        }
        throw new PaymentException("Payment method must be CASH or VISA");
    }
}
