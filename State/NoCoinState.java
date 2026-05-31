package State;

public class NoCoinState implements State {
    private VendingMachine vendingMachine;

    public NoCoinState(VendingMachine vendingMachine) {
        this.vendingMachine = vendingMachine;
    }

    @Override
    public void insertCoin() {
        System.out.println("You inserted a coin.");
        vendingMachine.setState(vendingMachine.getHasCoinState());
    }

    @Override
    public void ejectCoin() {
        System.out.println("You haven't inserted a coin.");
    }

    @Override
    public void turnCrank() {
        System.out.println("You turned, but there's no coin.");
    }

    @Override
    public void dispense() {
        System.out.println("You need to pay first.");
    }
}
