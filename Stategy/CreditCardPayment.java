package Stategy;

public class CreditCardPayment implements IPaymentGateway {
    private String cardNumber;
    private String name;

    public CreditCardPayment(String cardNumber, String name) {
        this.cardNumber = cardNumber;
        this.name = name;
    }

    @Override
    public void processPayment(double amount) {
        System.out.println("Processing credit card payment of $" + amount + " using card ending in " + cardNumber.substring(cardNumber.length() - 4));
    }
}
