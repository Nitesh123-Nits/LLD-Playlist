package Factory;

public interface INotification {
    void sendNotification(String message);
}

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

class MobilePushNotification implements INotification {
    public void sendNotification(String message) {
        System.out.println("Mobile Push notification sent with message: " + message);
    }
}

class NotificationFactory {
    public INotification getNotification(String type) {
        if (type.equals("Email")) {
            return new EmailNotification();
        } else if (type.equals("SMS")) {
            return new SMSNotification();
        } else if (type.equals("MobilePush")) {
            return new MobilePushNotification();
        } else {
            throw new IllegalArgumentException("Invalid notification type");
        }
    }
}

class Main {
    public static void main(String[] args) {
        NotificationFactory factory = new NotificationFactory();
        INotification notification = factory.getNotification("Email");
        notification.sendNotification("Hello World!");
    }
}
