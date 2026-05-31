package Stategy;

public class Test {
    public static void main(String[] args) {
        ShoppingCart cart = new ShoppingCart();

        // Pay using Credit Card
        cart.setPaymentGateway(new CreditCardPayment("1234567890123456", "John Doe"));
        cart.checkout(250.0);

        // Pay using PayPal
        cart.setPaymentGateway(new PayPalPayment("john.doe@example.com"));
        cart.checkout(120.50);
    }
}
