package FactoryMethod;

// 1. Product Interface
public interface INotification {
    void sendNotification(String message);
}

// 2. Concrete Products
class EmailNotification implements INotification {
    public void sendNotification(String message) {
        System.out.println("Email sent with message: " + message);
    }
}

class SMSNotification implements INotification {
    public void sendNotification(String message) {
        System.out.println("SMS sent with message: " + message);
    }
}

// 3. Creator/Factory Interface
abstract class NotificationFactory {
    // The Factory Method - defers instantiation to subclasses
    public abstract INotification createNotification();

    // The creator can also contain some core business logic that relies on the product
    public void send(String message) {
        INotification notification = createNotification();
        notification.sendNotification(message);
    }
}

// 4. Concrete Creators (Subclasses decide which class to instantiate)
class EmailNotificationFactory extends NotificationFactory {
    @Override
    public INotification createNotification() {
        return new EmailNotification();
    }
}

class SMSNotificationFactory extends NotificationFactory {
    @Override
    public INotification createNotification() {
        return new SMSNotification();
    }
}

class Main {
    public static void main(String[] args) {
        NotificationFactory emailFactory = new EmailNotificationFactory();
        emailFactory.send("Hello, this is an email notification");

        NotificationFactory smsFactory = new SMSNotificationFactory();
        smsFactory.send("Hello, this is an SMS notification");
    }
}
