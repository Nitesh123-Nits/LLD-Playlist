package Observer;

public class Test {
    public static void main(String[] args) {
        Product product = new Product("Laptop", 50000);

        IObserver emailObserver = new EmailObserver("example@email.com");
        IObserver smsObserver = new SMSObserver("1234567890");
        IObserver mobilePushObserver = new MobilePushObserver("device_id_123");

        product.registerObserver(emailObserver);
        product.registerObserver(smsObserver);
        product.registerObserver(mobilePushObserver);

        product.setPrice(55000); // This will notify all observers

        product.unregisterObserver(emailObserver);
        product.setPrice(60000); // This will only notify SMS and Mobile Push
    }
}