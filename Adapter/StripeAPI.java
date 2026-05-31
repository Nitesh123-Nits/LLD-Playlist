package Adapter;

public class StripeAPI {
    public void makePayment(double amountInDollars) {
        System.out.println("Payment processed successfully via Stripe: $" + amountInDollars);
    }
}
