package Stategy;

public class ShoppingCart {
    private IPaymentGateway paymentGateway;

    // Set the strategy dynamically
    public void setPaymentGateway(IPaymentGateway paymentGateway) {
        this.paymentGateway = paymentGateway;
    }

    public void checkout(double amount) {
        if (paymentGateway == null) {
            throw new IllegalStateException("Payment strategy not set!");
        }
        paymentGateway.processPayment(amount);
    }
}
