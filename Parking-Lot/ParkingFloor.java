package ParkingLot;

import java.util.ArrayList;
import java.util.List;

public class ParkingFloor {
    private int floorNumber;
    private List<ParkingSpot> spots;

    public ParkingFloor(int floorNumber, int numMotorcycleSpots, int numCompactSpots, int numLargeSpots) {
        this.floorNumber = floorNumber;
        this.spots = new ArrayList<>();

        int spotNumber = 1;
        for (int i = 0; i < numMotorcycleSpots; i++) {
            spots.add(new MotorcycleSpot(spotNumber++));
        }
        for (int i = 0; i < numCompactSpots; i++) {
            spots.add(new CompactSpot(spotNumber++));
        }
        for (int i = 0; i < numLargeSpots; i++) {
            spots.add(new LargeSpot(spotNumber++));
        }
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public List<ParkingSpot> getSpots() {
        return spots;
    }

    public ParkingSpot findAvailableSpot(Vehicle vehicle) {
        for (ParkingSpot spot : spots) {
            if (spot.isFree() && spot.canFitVehicle(vehicle)) {
                return spot;
            }
        }
        return null;
    }
}
