package ParkingLot;

public class Main {
    public static void main(String[] args) {
        ParkingLot parkingLot = ParkingLot.getInstance("Grand Center Parking");

        // Add 2 floors:
        // Floor 1: 2 motorcycle, 2 compact, 1 large spot
        // Floor 2: 1 motorcycle, 1 compact, 1 large spot
        parkingLot.addFloor(new ParkingFloor(1, 2, 2, 1));
        parkingLot.addFloor(new ParkingFloor(2, 1, 1, 1));

        System.out.println("--- Test 1: Park Vehicles ---");
        Vehicle car1 = new Car("CAR-1234");
        Vehicle bike1 = new Bike("BIKE-9999");
        Vehicle truck1 = new Truck("TRUCK-5555");
        Vehicle car2 = new Car("CAR-5678");

        Ticket t1 = parkingLot.parkVehicle(car1);
        Ticket t2 = parkingLot.parkVehicle(bike1);
        Ticket t3 = parkingLot.parkVehicle(truck1);
        Ticket t4 = parkingLot.parkVehicle(car2); 

        System.out.println("\n--- Test 2: Unpark and Pay Fee ---");
        try { Thread.sleep(100); } catch (InterruptedException e) {}
        parkingLot.unparkVehicle(t1);
        parkingLot.unparkVehicle(t2);

        System.out.println("\n--- Test 3: Park More Vehicles ---");
        Vehicle car3 = new Car("CAR-0000");
        Ticket t5 = parkingLot.parkVehicle(car3); 
        
        Vehicle truck2 = new Truck("TRUCK-7777");
        Ticket t6 = parkingLot.parkVehicle(truck2); 
        
        Vehicle truck3 = new Truck("TRUCK-8888");
        Ticket t7 = parkingLot.parkVehicle(truck3); 
    }
}
