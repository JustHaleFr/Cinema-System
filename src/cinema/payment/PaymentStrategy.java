package cinema.payment;

// Every payment method implements this interface (polymorphism).
public interface PaymentStrategy {
    boolean pay(double amount);
    String getMethodName();
}
