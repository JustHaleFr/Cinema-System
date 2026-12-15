package cinema.payment;

public class VisaPayment implements PaymentStrategy {
    private String card;
    private String cvv;

    public VisaPayment(String card, String cvv) {
        this.card = card;
        this.cvv = cvv;
    }

    // The card must be 16 digits and the CVV must be 3 digits.
    @Override
    public boolean pay(double amount) {
        return isNumber(card, 16) && isNumber(cvv, 3);
    }

    @Override
    public String getMethodName() {
        return "VISA";
    }

    // Helper: true if the text has exactly this length and every character is a digit.
    private boolean isNumber(String text, int length) {
        if (text.length() != length) {
            return false;
        }
        for (int i = 0; i < text.length(); i++) {
            if (text.charAt(i) < '0' || text.charAt(i) > '9') {
                return false;
            }
        }
        return true;
    }
}
