package ElevatorSystem;

enum Direction {
    UP,
    DOWN,
    IDLE
}

public class Elevator {
    private int id;
    private int currentFloor = 0;
    private Direction direction = Direction.IDLE;
    private boolean[] requests = new boolean[20]; // Supports floors 0 to 19

    public Elevator(int id) {
        this.id = id;
    }

    public int getId() {
        return id;
    }

    public int getCurrentFloor() {
        return currentFloor;
    }

    public Direction getDirection() {
        return direction;
    }

    public void addRequest(int floor) {
        if (floor >= 0 && floor < requests.length) {
            requests[floor] = true;
            if (direction == Direction.IDLE) {
                if (floor > currentFloor) {
                    direction = Direction.UP;
                } else if (floor < currentFloor) {
                    direction = Direction.DOWN;
                }
            }
        }
    }

    public boolean hasRequests() {
        for (boolean req : requests) {
            if (req) return true;
        }
        return false;
    }

    public void move() {
        if (direction == Direction.UP) {
            currentFloor++;
            System.out.println("Elevator " + id + " moved UP to floor: " + currentFloor);
            if (requests[currentFloor]) {
                requests[currentFloor] = false;
                System.out.println("Elevator " + id + " stopped at floor: " + currentFloor + " to serve request.");
            }
            if (!hasRequestsAbove()) {
                if (hasRequestsBelow()) {
                    direction = Direction.DOWN;
                } else {
                    direction = Direction.IDLE;
                }
            }
        } else if (direction == Direction.DOWN) {
            currentFloor--;
            System.out.println("Elevator " + id + " moved DOWN to floor: " + currentFloor);
            if (requests[currentFloor]) {
                requests[currentFloor] = false;
                System.out.println("Elevator " + id + " stopped at floor: " + currentFloor + " to serve request.");
            }
            if (!hasRequestsBelow()) {
                if (hasRequestsAbove()) {
                    direction = Direction.UP;
                } else {
                    direction = Direction.IDLE;
                }
            }
        }
    }

    private boolean hasRequestsAbove() {
        for (int i = currentFloor + 1; i < requests.length; i++) {
            if (requests[i]) return true;
        }
        return false;
    }

    private boolean hasRequestsBelow() {
        for (int i = currentFloor - 1; i >= 0; i--) {
            if (requests[i]) return true;
        }
        return false;
    }
}
