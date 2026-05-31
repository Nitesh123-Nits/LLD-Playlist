package Decorator;

public abstract class Pizza {
    public abstract String getDescription();
    public abstract double getCost();
}

class SimplePizza extends Pizza {
    public String getDescription() {
        return "Simple Pizza";
    }
    public double getCost() {
        return 100;
    }
}

abstract class PizzaDecorator extends Pizza {
    protected Pizza pizza;
    public PizzaDecorator(Pizza pizza) {
        this.pizza = pizza;
    }
    public String getDescription() {
        return pizza.getDescription();
    }
    public double getCost() {
        return pizza.getCost();
    }
}

class CheeseDecorator extends PizzaDecorator {
    public CheeseDecorator(Pizza pizza) {
        super(pizza);
    }
    public String getDescription() {
        return super.getDescription() + ", Cheese";
    }
    public double getCost() {
        return super.getCost() + 50;
    }
}

class PepperoniDecorator extends PizzaDecorator {
    public PepperoniDecorator(Pizza pizza) {
        super(pizza);
    }
    public String getDescription() {
        return super.getDescription() + ", Pepperoni";
    }
    public double getCost() {
        return super.getCost() + 100;
    }
}

class Main {
    public static void main(String[] args) {
        Pizza pizza = new SimplePizza();
        System.out.println(pizza.getDescription() + " cost: $" + pizza.getCost());

        pizza = new CheeseDecorator(pizza);
        System.out.println(pizza.getDescription() + " cost: $" + pizza.getCost());

        pizza = new PepperoniDecorator(pizza);
        System.out.println(pizza.getDescription() + " cost: $" + pizza.getCost());
    }
}
