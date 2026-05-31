package Stategy;

public class PayPalPayment implements IPaymentGateway {
    private String email;

    public PayPalPayment(String email) {
        this.email = email;
    }

    @Override
    public void processPayment(double amount) {
        System.out.println("Processing PayPal payment of $" + amount + " for account: " + email);
    }
}
