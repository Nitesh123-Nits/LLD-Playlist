public enum TripStatus {
    REQUESTED, SEARCHING, ACCEPTED,
    DRIVER_ARRIVED, STARTED,
    COMPLETED, CANCELLED;

    public boolean isTerminal() {
        return this == COMPLETED
            || this == CANCELLED;
    }
    public boolean canCancel() {
        return this == REQUESTED
            || this == SEARCHING
            || this == ACCEPTED;
    }
}
public enum DriverStatus {
    OFFLINE, ONLINE, ON_TRIP, ON_BREAK
}

public final class Location {
    private final double latitude;
    private final double longitude;

    // Haversine formula — great-circle distance
    public double distanceTo(Location other) {
        final double R = 6371.0; // km
        double dLat = Math.toRadians(
            other.latitude - this.latitude);
        double dLon = Math.toRadians(
            other.longitude - this.longitude);
        double a = Math.sin(dLat/2) * Math.sin(dLat/2)
            + Math.cos(Math.toRadians(this.latitude))
            * Math.cos(Math.toRadians(other.latitude))
            * Math.sin(dLon/2) * Math.sin(dLon/2);
        return R * 2
            * Math.atan2(Math.sqrt(a),
                          Math.sqrt(1-a));
    }
}

public class NoDriverAvailableException
    extends RideSharingException {
    public NoDriverAvailableException(
            Location loc,
            double radiusKm) {
        super("No drivers within "
            + radiusKm + " km");
    }
}
public class InvalidTripStatusException
    extends RideSharingException {
    public InvalidTripStatusException(
            TripStatus current,
            TripStatus requested) {
        super("Cannot go from " + current
              + " to " + requested);
    }
}

public interface IDriverRepository {
    List<Driver> findOnlineNear(
        Location pickup,
        double radiusKm,
        VehicleType vehicleType);
    void updateLocation(
        String driverId, Location loc);
    void updateStatus(
        String driverId, DriverStatus s);
    Optional<Driver> findById(String id);
}
// In-memory geospatial impl filters
// by distanceTo(pickup) 

public interface IDriverMatchingStrategy {
    Optional<Driver> findBestDriver(
        List<Driver> candidates,
        Location pickup);
}

// Nearest — sort by distance
public class NearestDriverStrategy
    implements IDriverMatchingStrategy {
    public Optional<Driver> findBestDriver(
            List<Driver> drivers,
            Location pickup) {
        return drivers.stream()
            .min(Comparator.comparingDouble(d ->
                d.getLocation()
                 .distanceTo(pickup)));
    }
}

// High-rating driver preferred
public class RatingWeightedStrategy
    implements IDriverMatchingStrategy {
    public Optional<Driver> findBestDriver(
            List<Driver> d, Location p) {
        // score = rating / distance
        return d.stream().max(
            Comparator.comparingDouble(dr ->
                dr.getRating() /
                dr.getLocation().distanceTo(p)));
    }
}

public interface IFareStrategy {
    double calculateFare(Trip trip);
}
public class BaseFareStrategy
    implements IFareStrategy {
    public double calculateFare(Trip t) {
        double distKm =
            t.getPickup().distanceTo(
                t.getDropoff());
        long mins = Duration.between(
            t.getStartTime(),
            t.getEndTime()).toMinutes();
        return BASE + (distKm * PER_KM)
                    + (mins * PER_MIN);
    }
}
public class SurgePricingDecorator
    implements IFareStrategy {
    private final IFareStrategy inner;
    private final double surgeMultiplier;

    public double calculateFare(Trip t) {
        return inner.calculateFare(t)
               * surgeMultiplier;
    }
}
// 1.5x during peak hours:
IFareStrategy fare =
    new SurgePricingDecorator(
        new BaseFareStrategy(), 1.5);

public interface ILocationObserver {
    void onDriverLocationUpdate(
        String driverId,
        Location newLocation);
    void onTripStatusChange(
        String tripId,
        TripStatus newStatus);
}

public class RiderNotificationObserver
    implements ILocationObserver {
    public void onDriverLocationUpdate(
            String dId, Location loc) {
        // Push WebSocket update to rider app
        pushService.sendLocation(dId, loc);
    }
    public void onTripStatusChange(
            String tripId, TripStatus s) {
        notifier.push(tripId,
            "Status: " + s);
    }
}

public Trip requestTrip(TripRequest req) {
    Rider rider = riderRepo
        .findById(req.getRiderId())
        .orElseThrow(RiderNotFoundException::new);

    // 1. Find candidates within 5km
    List<Driver> candidates = driverRepo
        .findOnlineNear(req.getPickup(),
            5.0, req.getVehicleType());

    if (candidates.isEmpty())
        throw new NoDriverAvailableException(
            req.getPickup(), 5.0);

    // 2. Select best driver via strategy
    Driver driver = matchingStrategy
        .findBestDriver(candidates,
            req.getPickup())
        .orElseThrow(NoDriverAvailableException::new);

    // 3. Create and persist trip
    Trip trip = new Trip(rider, driver, req);
    tripRepo.save(trip);
    driverRepo.updateStatus(driver.getId(),
        DriverStatus.ON_TRIP);

    // 4. Notify observers
    observers.forEach(o ->
        o.onTripStatusChange(
            trip.getId(), TripStatus.ACCEPTED));

    return trip;
}

public class RideSharingFacade {
    private final TripManager   tripMgr;
    private final DriverManager driverMgr;

    public TripDetails requestTrip(
            String riderId, Location pickup,
            Location dropoff,
            VehicleType type) {
        TripRequest req = new TripRequest(
            riderId, pickup, dropoff, type);
        Trip trip = tripMgr.requestTrip(req);
        return TripDetails.from(trip);
    }

    public void startTrip(String tripId) {
        tripMgr.startTrip(tripId);
    }

    public Receipt completeTrip(String tripId) {
        return tripMgr.completeTrip(tripId);
    }

    public void updateLocation(
            String driverId, Location loc) {
        driverMgr.updateLocation(driverId, loc);
    }
}
// Usage:
RideSharingFacade app = new RideSharingFacade();
TripDetails td = app.requestTrip(
    "R001",
    new Location(19.076, 72.877),
    new Location(19.122, 72.908),
    VehicleType.ECONOMY);
