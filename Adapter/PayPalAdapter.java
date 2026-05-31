package Adapter;

public class PayPalAdapter implements PaymentProcessor {
    private PayPalAPI payPalAPI;

    public PayPalAdapter(PayPalAPI payPalAPI) {
        this.payPalAPI = payPalAPI;
    }

    @Override
    public void pay(double amount) {
        // PayPal API uses cents, so we convert dollars to cents
        double amountInCents = amount * 100;
        payPalAPI.sendPayment(amountInCents);
    }
}
