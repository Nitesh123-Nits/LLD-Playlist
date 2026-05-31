package Observer;

import java.util.List;
import java.util.ArrayList;

public interface ISubject {
    void registerObserver(IObserver observer);
    void unregisterObserver(IObserver observer);
    void notifyObservers();
}

class Product implements ISubject { 
    private String name;
    private double price;
    private List<IObserver> observers = new ArrayList<>();

    public Product(String name, double price) {
        this.name = name;
        this.price = price;
    }

    @Override
    public void registerObserver(IObserver observer) {
        observers.add(observer);
    }

    @Override
    public void unregisterObserver(IObserver observer) {
        observers.remove(observer);
    }

    @Override
    public void notifyObservers() {
        for (IObserver observer : observers) {
            observer.update(name + " price changed to " + price);
        }
    }

    public void setPrice(double price) {
        this.price = price;
        notifyObservers();
    }
}