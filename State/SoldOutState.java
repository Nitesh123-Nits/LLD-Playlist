package State;

public class SoldOutState implements State {
    private VendingMachine vendingMachine;

    public SoldOutState(VendingMachine vendingMachine) {
        this.vendingMachine = vendingMachine;
    }

    @Override
    public void insertCoin() {
        System.out.println("You can't insert a coin, the machine is sold out.");
    }

    @Override
    public void ejectCoin() {
        System.out.println("You can't eject, you haven't inserted a coin yet.");
    }

    @Override
    public void turnCrank() {
        System.out.println("You turned, but there are no items.");
    }

    @Override
    public void dispense() {
        System.out.println("No item dispensed.");
    }
}
