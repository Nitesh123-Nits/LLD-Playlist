package Observer;

public interface IObserver {
    void update(String message);
}

class EmailObserver implements IObserver {
    private String email;
    public EmailObserver(String email) {
        this.email = email;
    }
    @Override
    public void update(String message) {
        System.out.println("Email sent to " + email + " with message: " + message);
    }
}

class SMSObserver implements IObserver {
    private String phoneNumber;
    public SMSObserver(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
    @Override
    public void update(String message) {
        System.out.println("SMS sent to " + phoneNumber + " with message: " + message);
    }
}

class MobilePushObserver implements IObserver {
    private String deviceId;
    public MobilePushObserver(String deviceId) {
        this.deviceId = deviceId;
    }
    @Override
    public void update(String message) {
        System.out.println("Mobile Push notification sent to " + deviceId + " with message: " + message);
    }
}