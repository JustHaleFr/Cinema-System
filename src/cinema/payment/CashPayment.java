package cinema.payment;

public class CashPayment implements PaymentStrategy {
    @Override
    public boolean pay(double amount) {
        return true; // the cashier takes the cash
    }

    @Override
    public String getMethodName() {
        return "CASH";
    }
}
