package State;

public class SoldState implements State {
    private VendingMachine vendingMachine;

    public SoldState(VendingMachine vendingMachine) {
        this.vendingMachine = vendingMachine;
    }

    @Override
    public void insertCoin() {
        System.out.println("Please wait, we're already giving you an item.");
    }

    @Override
    public void ejectCoin() {
        System.out.println("Sorry, you already turned the crank.");
    }

    @Override
    public void turnCrank() {
        System.out.println("Turning twice doesn't get you another item!");
    }

    @Override
    public void dispense() {
        vendingMachine.releaseItem();
        if (vendingMachine.getCount() > 0) {
            vendingMachine.setState(vendingMachine.getNoCoinState());
        } else {
            System.out.println("Oops, out of items!");
            vendingMachine.setState(vendingMachine.getSoldOutState());
        }
    }
}
