package ParkingLot;

public abstract class ParkingSpot {
    private int spotNumber;
    private Vehicle vehicle;
    private boolean isFree = true;

    public ParkingSpot(int spotNumber) {
        this.spotNumber = spotNumber;
    }

    public int getSpotNumber() {
        return spotNumber;
    }

    public boolean isFree() {
        return isFree;
    }

    public abstract boolean canFitVehicle(Vehicle vehicle);

    public void park(Vehicle vehicle) {
        if (!canFitVehicle(vehicle)) {
            throw new IllegalArgumentException("Vehicle type cannot fit in this spot.");
        }
        this.vehicle = vehicle;
        this.isFree = false;
    }

    public void unpark() {
        this.vehicle = null;
        this.isFree = true;
    }

    public Vehicle getVehicle() {
        return vehicle;
    }
}

class CompactSpot extends ParkingSpot {
    public CompactSpot(int spotNumber) {
        super(spotNumber);
    }
    @Override
    public boolean canFitVehicle(Vehicle vehicle) {
        return vehicle.getType() == VehicleType.CAR;
    }
}

class MotorcycleSpot extends ParkingSpot {
    public MotorcycleSpot(int spotNumber) {
        super(spotNumber);
    }
    @Override
    public boolean canFitVehicle(Vehicle vehicle) {
        return vehicle.getType() == VehicleType.BIKE;
    }
}

class LargeSpot extends ParkingSpot {
    public LargeSpot(int spotNumber) {
        super(spotNumber);
    }
    @Override
    public boolean canFitVehicle(Vehicle vehicle) {
        return vehicle.getType() == VehicleType.TRUCK || vehicle.getType() == VehicleType.CAR;
    }
}
