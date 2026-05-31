public enum BookingStatus {
    INITIATED, PAYMENT_PENDING,
    CONFIRMED, CANCELLED, REFUNDED;

    public boolean isTerminal() {
        return this == CANCELLED
            || this == REFUNDED;
    }

    public boolean canTransitionTo(
            BookingStatus next) {
        return switch (this) {
            case INITIATED ->
                next == PAYMENT_PENDING
                    || next == CANCELLED;
            case PAYMENT_PENDING ->
                next == CONFIRMED
                    || next == CANCELLED;
            case CONFIRMED ->
                next == REFUNDED;
            default -> false;
        };
    }
}

public enum SeatCategory {
    ECONOMY(150.0),
    PREMIUM(220.0),
    PLATINUM(300.0),
    RECLINER(500.0);

    private final double basePrice;
    SeatCategory(double p) {
        basePrice = p;
    }
    public double getBasePrice() {
        return basePrice;
    }
}

public enum SeatStatus {
    AVAILABLE, LOCKED, BOOKED, MAINTENANCE
}

public abstract class Seat {
    protected String       seatId;
    protected SeatCategory category;
    protected volatile
        SeatStatus status = SeatStatus.AVAILABLE;

    public abstract double getPrice();

    public synchronized boolean lock() {
        if (status != SeatStatus.AVAILABLE)
            return false;
        status = SeatStatus.LOCKED;
        return true;
    }

    public synchronized void book() {
        status = SeatStatus.BOOKED;
    }

    public synchronized void release() {
        status = SeatStatus.AVAILABLE;
    }
}

public class EconomySeat
    extends Seat {
    public double getPrice() {
        return SeatCategory
            .ECONOMY.getBasePrice();
    }
}

public class Show {
    private String      showId;
    private Movie      movie;
    private Screen     screen;
    private LocalDateTime startTime;
    private ShowStatus status;

    // Snapshot of seat statuses per show.
    // Multiple shows can use same screen
    // at different times — normalize here.
    private final ConcurrentHashMap<
        String, SeatStatus> seatStatusMap
        = new ConcurrentHashMap<>();

    public boolean isSeatAvailable(String sid) {
        return seatStatusMap.get(sid)
            == SeatStatus.AVAILABLE;
    }
}

public class BookingException
    extends RuntimeException {
    public BookingException(String m) {
        super(m);
    }
    public BookingException(
            String m, Throwable cause) {
        super(m, cause);
    }
}

public class SeatAlreadyBookedException
    extends BookingException {
    private final String seatId;
    public SeatAlreadyBookedException(String s) {
        super("Seat already booked: " + s);
        this.seatId = s;
    }
}

public class BookingExpiredException
    extends BookingException {
    public BookingExpiredException(String id) {
        super("Booking expired: " + id +
              ". Seats released.");
    }
}

public interface IBookingRepository {
    void  save(Booking booking);
    Optional<Booking>
        findById(String bookingId);
    List<Booking>
        findByUser(String userId);
    List<Booking>
        findExpired(LocalDateTime before);
}

public class InMemoryBookingRepository
    implements IBookingRepository {
    private final ConcurrentHashMap<
        String, Booking> store
        = new ConcurrentHashMap<>();

    public List<Booking>
        findExpired(LocalDateTime cutoff) {
        return store.values().stream()
            .filter(b ->
                b.getStatus()
                    == BookingStatus.PAYMENT_PENDING
                && b.getCreatedAt()
                    .isBefore(cutoff))
            .toList();
    }
}

public interface IPricingStrategy {
    double calculate(Booking booking);
}

// Base — seat category price × count
public class BasePricingStrategy
    implements IPricingStrategy {
    public double calculate(Booking b) {
        return b.getSeats().stream()
            .mapToDouble(Seat::getPrice)
            .sum();
    }
}

// Decorator — member 10% discount
public class MemberDiscountDecorator
    implements IPricingStrategy {
    private final IPricingStrategy inner;
    public double calculate(Booking b) {
        double base = inner.calculate(b);
        return b.getUser().isMember()
            ? base * 0.9 : base;
    }
}

// Decorator — weekend surge 1.25×
public class WeekendSurgeDecorator
    implements IPricingStrategy {
    private final IPricingStrategy inner;
    public double calculate(Booking b) {
        double base = inner.calculate(b);
        boolean isWeekend = DayOfWeek
            .from(b.getShow()
                .getStartTime())
            .getValue() >= 6;
        return isWeekend ? base * 1.25 : base;
    }
}

public interface IPaymentProcessor {
    Payment process(
        String bookingId,
        double amount,
        PaymentMethod method
    );
}

public class UPIPaymentProcessor
    implements IPaymentProcessor {
    public Payment process(String bId,
            double amount, PaymentMethod m) {
        // Call UPI gateway
        Payment p = new Payment(bId, amount, m);
        p.setStatus(PaymentStatus.SUCCESS);
        return p;
    }
}

// Observer for notifications
public interface IBookingObserver {
    void onBookingConfirmed(Booking b);
    void onBookingCancelled(Booking b);
}

public class EmailNotificationObserver
    implements IBookingObserver {
    public void onBookingConfirmed(Booking b) {
        emailService.send(
            b.getUser().getEmail(),
            "Booking confirmed: "
                + b.getBookingId());
    }
}

// Build pricing chain at runtime:
// Base → MemberDiscount → Surge
IPricingStrategy pricing =
    new WeekendSurgeDecorator(
        new MemberDiscountDecorator(
            new BasePricingStrategy()));

// Computed fee for member on weekend:
// Base: 300 (1 Platinum seat)
// After MemberDiscount: 300 × 0.9 = 270
// After Surge: 270 × 1.25 = 337.50

// Add more decorators without changing
// anything in BookingManager:
IPricingStrategy withPromo =
    new PromoCodeDecorator(pricing,
        "BLOCKBUSTER");

public synchronized Booking
    bookSeats(String showId, String userId,
              List<String> seatIds,
              PaymentMethod method) {

    Show show = showRepo.findById(showId)
        .orElseThrow(ShowNotFoundException::new);
    User user = userRepo.findById(userId)
        .orElseThrow(() -> new UserNotFoundException(userId));

    // Step 1: Lock all seats atomically
    List<Seat> seats = seatIds.stream()
        .map(id -> seatRepo.findById(id)
            .orElseThrow(() -> new SeatNotFoundException(id)))
        .peek(seat -> {
            if (!seat.lock())
                throw new
                    SeatAlreadyBookedException(
                        seat.getSeatId());
        }).toList();

    Booking booking = new Booking(
        user, show, seats);
    double amount = pricing.calculate(booking);
    booking.setTotalAmount(amount);
    bookingRepo.save(booking);

    try {
        Payment pmt = paymentProcessor.process(
            booking.getId(), amount, method);

        // Step 5a: Confirm
        seats.forEach(Seat::book);
        booking.setStatus(
            BookingStatus.CONFIRMED);
        observers.forEach(o ->
            o.onBookingConfirmed(booking));
        return booking;

    } catch (PaymentFailedException e) {
        // Step 5b: Rollback
        seats.forEach(Seat::release);
        booking.setStatus(
            BookingStatus.CANCELLED);
        throw e;
    }
}

public class BookingSystemFacade {
    private final BookingManager  bookingMgr;
    private final ShowManager     showMgr;
    private final UserManager     userMgr;

    public List<ShowDto> searchShows(
            String movieId, String city,
            LocalDate date) {
        return showMgr.search(movieId, city, date);
    }

    public SeatMapDto
        getAvailableSeats(String showId) {
        return showMgr.getSeatMap(showId);
    }

    public BookingConfirmation bookSeats(
            String showId, String userId,
            List<String> seatIds,
            PaymentMethod method) {
        Booking b = bookingMgr.bookSeats(
            showId, userId, seatIds, method);
        return BookingConfirmation.from(b);
    }

    public void cancelBooking(String bid) {
        bookingMgr.cancel(bid);
    }
}

// Clean usage:
BookingSystemFacade bsf =
    new BookingSystemFacade();
BookingConfirmation c = bsf.bookSeats(
    "SH001", "U123",
    List.of("A1", "A2"),
    PaymentMethod.UPI);
