package ParkingLot;

public class Ticket {
    private String ticketId;
    private String licensePlate;
    private int floorNumber;
    private int spotNumber;
    private long entryTime;

    public Ticket(String ticketId, String licensePlate, int floorNumber, int spotNumber) {
        this.ticketId = ticketId;
        this.licensePlate = licensePlate;
        this.floorNumber = floorNumber;
        this.spotNumber = spotNumber;
        this.entryTime = System.currentTimeMillis();
    }

    public String getTicketId() {
        return ticketId;
    }

    public String getLicensePlate() {
        return licensePlate;
    }

    public int getFloorNumber() {
        return floorNumber;
    }

    public int getSpotNumber() {
        return spotNumber;
    }

    public long getEntryTime() {
        return entryTime;
    }
}
