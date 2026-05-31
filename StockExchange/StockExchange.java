public enum OrderSide { BUY, SELL }
public enum OrderType {
    MARKET, LIMIT, STOP, STOP_LIMIT
}
public enum OrderStatus {
    OPEN, PARTIALLY_FILLED,
    FILLED, CANCELLED, REJECTED;

    public boolean isTerminal() {
        return this == FILLED
            || this == CANCELLED
            || this == REJECTED;
    }
}

public class OrderBook {
    private final String symbol;

    // Bids: highest price first (MaxPQ)
    private final PriorityQueue<Order> bids =
        new PriorityQueue<>(
            Comparator.comparingDouble(
                Order::getLimitPrice).reversed()
            .thenComparing(Order::getCreatedAt));

    // Asks: lowest price first (MinPQ)
    private final PriorityQueue<Order> asks =
        new PriorityQueue<>(
            Comparator.comparingDouble(
                Order::getLimitPrice)
            .thenComparing(Order::getCreatedAt));

    public void addOrder(Order order) {
        if (order.getSide() == OrderSide.BUY)
            bids.add(order);
        else
            asks.add(order);
    }
}

public class ExchangeException
    extends RuntimeException {}

public class InsufficientFundsException
    extends ExchangeException {
    public InsufficientFundsException(
            double bal, double req) {
        super("Balance: " + bal +
              ", Required: " + req);
    }
}

public class MarketClosedException
    extends ExchangeException {
    public MarketClosedException() {
        super("Market is currently closed");
    }
}

public interface IMatchingStrategy {
    List<Trade> match(OrderBook book,
                          Order incomingOrder);
}

public class PriceTimePriorityStrategy
    implements IMatchingStrategy {

    public List<Trade> match(
            OrderBook book,Order incoming) {
        List<Trade> trades = new ArrayList<>();

        PriorityQueue<Order> opposite =
            incoming.getSide() == OrderSide.BUY
            ? book.getAsks()   // buy matches asks
            : book.getBids();  // sell matches bids

        while (!opposite.isEmpty()
            && incoming.getRemainingQty() > 0
            && canMatch(incoming, opposite.peek())) {

            Order best = opposite.poll();
            int fillQty = Math.min(
                incoming.getRemainingQty(),
                best.getRemainingQty());

            trades.add(new Trade(incoming, best,
                fillQty, best.getLimitPrice()));

            incoming.fill(fillQty);
            best.fill(fillQty);

            if (!best.isFilled())
                opposite.add(best); // put back
        }

        if (!incoming.isFilled()
            && incoming.getType() == OrderType.LIMIT)
            book.addOrder(incoming); // rest in book

        return trades;
    }
}

public interface IMarketDataObserver {
    void onTrade(Trade trade);
    void onOrderBookChanged(String symbol);
}

public class MarketDataFeedService
    implements IMarketDataObserver {

    public void onTrade(Trade trade) {
        // Update last price, volume, OHLC
        stockService.updateOnTrade(trade);
        // Broadcast to subscribers (WebSocket)
        subscribers.forEach(s ->
            s.notify(trade));
    }
}

public interface IOrderValidator {
    void validate(Order order, Trader trader);
}

public interface IFeeStrategy {
    double calculateFee(Trade trade);
}

public OrderConfirmation
    placeOrder(Order order) {

    // Validate
    validator.validate(order,
        traderRepo.findById(order.getTraderId())
                  .orElseThrow(() -> new TraderNotFoundException(order.getTraderId())));

    // Per-symbol lock
    Lock lock = symbolLocks
        .computeIfAbsent(order.getSymbol(),
            k -> new ReentrantLock());
    lock.lock();
    try {
        OrderBook book = bookRepo
            .getBook(order.getSymbol());
        List<Trade> trades =
            strategy.match(book, order);

        trades.forEach(t -> {
            settleTrade(t);
            tradeRepo.save(t);
            observers.forEach(o ->
                o.onTrade(t));
        });

        orderRepo.save(order);
        return new OrderConfirmation(order, trades);
    } finally { lock.unlock(); }
}

public class ExchangeFacade {
    private final OrderMatchingManager mgr;

    public OrderConfirmation placeOrder(
            String traderId, String symbol,
            OrderSide side, OrderType type,
            int qty, double limitPrice) {
        Order order = new Order(
            traderId, symbol, qty,
            limitPrice, side, type);
        return mgr.placeOrder(order);
    }

    public void cancelOrder(String orderId) {
        mgr.cancelOrder(orderId);
    }

    public OrderBookSnapshot
        getOrderBook(String symbol) {
        return mgr.getSnapshot(symbol);
    }
}

// Usage:
ExchangeFacade ex = new ExchangeFacade();
OrderConfirmation c = ex.placeOrder(
    "T001", "AAPL", OrderSide.BUY,
    OrderType.LIMIT, 100, 175.50);
