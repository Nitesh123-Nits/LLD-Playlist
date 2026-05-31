package Adapter;

public class Main {
    public static void main(String[] args) {
        // Using Stripe via Adapter
        StripeAPI stripe = new StripeAPI();
        PaymentProcessor stripeProcessor = new StripeAdapter(stripe);
        stripeProcessor.pay(150.0);

        // Using PayPal via Adapter
        PayPalAPI paypal = new PayPalAPI();
        PaymentProcessor paypalProcessor = new PayPalAdapter(paypal);
        paypalProcessor.pay(75.50);
    }
}
