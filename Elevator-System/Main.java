package ElevatorSystem;

public class Main {
    public static void main(String[] args) {
        ElevatorController controller = new ElevatorController(2); // 2 elevators

        System.out.println("--- Test 1: Submit Requests ---");
        controller.requestElevator(5, Direction.UP);
        controller.requestElevator(3, Direction.UP);
        controller.requestElevator(10, Direction.DOWN);

        System.out.println("\n--- Test 2: Simulating Elevator Movement ---");
        int step = 1;
        while (controller.hasPendingRequests()) {
            System.out.println("\n--- Step " + (step++) + " ---");
            controller.step();
            try { Thread.sleep(10); } catch (InterruptedException e) {}
        }
        System.out.println("\nAll requests served successfully.");
    }
}
