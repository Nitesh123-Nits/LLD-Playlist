package ParkingLot;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ParkingLot {
    private static ParkingLot instance;
    private String name;
    private List<ParkingFloor> floors;

    private ParkingLot(String name) {
        this.name = name;
        this.floors = new ArrayList<>();
    }

    public static synchronized ParkingLot getInstance(String name) {
        if (instance == null) {
            instance = new ParkingLot(name);
        }
        return instance;
    }

    public void addFloor(ParkingFloor floor) {
        floors.add(floor);
    }

    public Ticket parkVehicle(Vehicle vehicle) {
        for (ParkingFloor floor : floors) {
            ParkingSpot spot = floor.findAvailableSpot(vehicle);
            if (spot != null) {
                spot.park(vehicle);
                String ticketId = UUID.randomUUID().toString();
                System.out.println("Vehicle " + vehicle.getLicensePlate() + " parked on Floor " + floor.getFloorNumber() + " at Spot " + spot.getSpotNumber());
                return new Ticket(ticketId, vehicle.getLicensePlate(), floor.getFloorNumber(), spot.getSpotNumber());
            }
        }
        System.out.println("Parking Lot is full for vehicle: " + vehicle.getLicensePlate() + " (" + vehicle.getType() + ")");
        return null;
    }

    public boolean unparkVehicle(Ticket ticket) {
        if (ticket == null) return false;
        
        for (ParkingFloor floor : floors) {
            if (floor.getFloorNumber() == ticket.getFloorNumber()) {
                for (ParkingSpot spot : floor.getSpots()) {
                    if (spot.getSpotNumber() == ticket.getSpotNumber() && !spot.isFree()) {
                        spot.unpark();
                        long duration = System.currentTimeMillis() - ticket.getEntryTime();
                        double fee = calculateFee(duration);
                        System.out.println("Vehicle " + ticket.getLicensePlate() + " left floor " + floor.getFloorNumber() + ", spot " + spot.getSpotNumber() + ". Paid fee: $" + fee);
                        return true;
                    }
                }
            }
        }
        return false;
    }

    private double calculateFee(long durationMs) {
        // Standard rate: $10 per hour (or fraction thereof)
        double hours = (double) durationMs / (1000 * 60 * 60);
        if (hours <= 1.0) {
            return 10.0;
        }
        return Math.ceil(hours) * 10.0;
    }
}
