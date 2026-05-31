package State;

public class Main {
    public static void main(String[] args) {
        VendingMachine vendingMachine = new VendingMachine(2);

        System.out.println("--- Test 1: Dispense Item ---");
        vendingMachine.insertCoin();
        vendingMachine.turnCrank();

        System.out.println("\n--- Test 2: Sold Out Behavior ---");
        vendingMachine.insertCoin();
        vendingMachine.turnCrank();

        System.out.println("\n--- Test 3: Insert Coin on Sold Out ---");
        vendingMachine.insertCoin();
    }
}
