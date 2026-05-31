package Adapter;

public class PayPalAPI {
    public void sendPayment(double amountInCents) {
        System.out.println("Payment processed successfully via PayPal: " + amountInCents + " cents");
    }
}
