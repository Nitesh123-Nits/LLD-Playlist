package ElevatorSystem;

import java.util.ArrayList;
import java.util.List;

public class ElevatorController {
    private List<Elevator> elevators;

    public ElevatorController(int numElevators) {
        this.elevators = new ArrayList<>();
        for (int i = 1; i <= numElevators; i++) {
            elevators.add(new Elevator(i));
        }
    }

    public void requestElevator(int floor, Direction direction) {
        Elevator bestElevator = findBestElevator(floor, direction);
        System.out.println("Assigned request at floor " + floor + " (" + direction + ") to Elevator " + bestElevator.getId());
        bestElevator.addRequest(floor);
    }

    private Elevator findBestElevator(int floor, Direction direction) {
        Elevator best = null;
        int minDistance = Integer.MAX_VALUE;

        for (Elevator elevator : elevators) {
            int distance = Math.abs(elevator.getCurrentFloor() - floor);
            
            // Calculate heuristic cost: prefer elevators moving towards the request or idle ones
            boolean isMovingTowards = (elevator.getDirection() == Direction.UP && floor > elevator.getCurrentFloor()) ||
                                      (elevator.getDirection() == Direction.DOWN && floor < elevator.getCurrentFloor());
            
            int cost = distance;
            if (elevator.getDirection() != Direction.IDLE && !isMovingTowards) {
                cost += 20; // Penalty if moving away
            }

            if (cost < minDistance) {
                minDistance = cost;
                best = elevator;
            }
        }
        return best;
    }

    public void step() {
        for (Elevator elevator : elevators) {
            if (elevator.hasRequests() || elevator.getDirection() != Direction.IDLE) {
                elevator.move();
            }
        }
    }

    public boolean hasPendingRequests() {
        for (Elevator elevator : elevators) {
            if (elevator.hasRequests()) return true;
        }
        return false;
    }
}
