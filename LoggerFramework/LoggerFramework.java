public enum LogLevel {
    DEBUG(0), INFO(1), WARN(2),
    ERROR(3), FATAL(4);

    private final int severity;
    LogLevel(int s) { severity = s; }
    public int getSeverity() {
        return severity;
    }

    public boolean isAtLeast(LogLevel min) {
        return this.severity >= min.severity;
    }
}

public final class LogMessage {
    private final LogLevel   level;
    private final String    message;
    private final Instant   timestamp;
    private final String    threadName;
    private final String    className;
    private final Throwable throwable; // nullable

    public LogMessage(LogLevel lvl, String msg,
            String cls, Throwable t) {
        this.level      = lvl;
        this.message    = msg;
        this.timestamp  = Instant.now();
        this.threadName = Thread.currentThread()
                                  .getName();
        this.className  = cls;
        this.throwable  = t;
    }
    // Only getters — fully immutable
}

public interface ILogStorage {
    void save(LogMessage msg);
    List<LogMessage> findByLevel(LogLevel level);
    List<LogMessage> findBetween(
        Instant from, Instant to);
}

public class InMemoryLogStore
    implements ILogStorage {
    private final ConcurrentLinkedQueue<
        LogMessage> store
        = new ConcurrentLinkedQueue<>();

    public void save(LogMessage msg) {
        store.add(msg);
    }
}

public abstract class LogSink {
    protected LogSink  nextSink;
    protected LogLevel minLevel;

    public void setNext(LogSink next) {
        this.nextSink = next;
    }

    public final void handle(LogMessage msg) {
        if (msg.getLevel()
                .isAtLeast(minLevel)) {
            write(msg);
        }
        if (nextSink != null) {
            nextSink.handle(msg); // forward
        }
    }

    protected abstract void write(
        LogMessage msg);
}

public class ConsoleAppender
    extends LogSink {
    private final IFormatter formatter;

    protected void write(LogMessage msg) {
        System.out.println(
            formatter.format(msg));
    }
}

public class FileAppender
    extends LogSink {
    private final String     filePath;
    private final IFormatter formatter;

    protected void write(LogMessage msg) {
        try (FileWriter fw =
                new FileWriter(filePath, true)) {
            fw.write(formatter.format(msg) + "\n");
        } catch (IOException e) {
            throw new SinkWriteException(e);
        }
    }
}

// Formatter Strategy:
public interface IFormatter {
    String format(LogMessage msg);
}

public class JSONFormatter
    implements IFormatter {
    public String format(LogMessage m) {
        return new JsonBuilder()
            .add("level", m.getLevel())
            .add("msg", m.getMessage())
            .add("ts", m.getTimestamp())
            .build();
    }
}

// Decouple callers from I/O
public class AsyncLogManager {
    private final BlockingQueue<LogMessage>
        queue = new LinkedBlockingQueue<>(10000);
    private final LogSink sinkChain;

    public AsyncLogManager(LogSink chain) {
        sinkChain = chain;
        // Background writer thread
        Thread writer = new Thread(() -> {
            while (!Thread.interrupted()) {
                try {
                    LogMessage msg =
                        queue.take(); // blocks
                    sinkChain.handle(msg);
                } catch (InterruptedException e) {
                    Thread.currentThread()
                          .interrupt();
                }
            }
        });
        writer.setDaemon(true);
        writer.start();
    }

    public void log(LogMessage msg) {
        queue.offer(msg); // non-blocking
    }
}

public class LogManager {
    private LogSink       sinkChain;
    private LogLevel      minimumLevel;
    private AsyncLogManager asyncMgr;

    public void log(LogMessage msg) {
        if (!msg.getLevel()
                .isAtLeast(minimumLevel)) {
            return; // filter below threshold
        }

        if (asyncMgr != null) {
            asyncMgr.log(msg); // async path
        } else {
            try {
                sinkChain.handle(msg); // sync
            } catch (SinkWriteException e) {
                // Absorb — log to stderr, never crash
                System.err.println(
                    "Logger error: " + e.getMessage());
            }
        }
    }
}

public class Logger {
    private static volatile Logger INSTANCE;
    private final LogManager mgr;

    public static Logger getInstance() {
        if (INSTANCE == null) {
            synchronized (Logger.class) {
                if (INSTANCE == null)
                    INSTANCE = new Logger();
            }
        }
        return INSTANCE;
    }

    public void debug(String msg) {
        log(LogLevel.DEBUG, msg, null);
    }
    public void info(String msg) {
        log(LogLevel.INFO, msg, null);
    }
    public void error(String msg, Throwable t) {
        log(LogLevel.ERROR, msg, t);
    }
    public void fatal(String msg, Throwable t) {
        log(LogLevel.FATAL, msg, t);
    }
    private void log(LogLevel lvl, String msg,
            Throwable t) {
        String caller = Thread
            .currentThread().getStackTrace()[3]
            .getClassName();
        mgr.log(new LogMessage(lvl, msg, caller, t));
    }
}

// Usage — any class in JVM:
Logger log = Logger.getInstance();
log.info("Server started on port 8080");
log.error("DB connection failed", ex);

// Build: Console ? File ? DB
IFormatter json = new JSONFormatter();

LogSink console =
    new ConsoleAppender(LogLevel.DEBUG, json);
LogSink file =
    new FileAppender(LogLevel.WARN, json,
        "/logs/app.log");
LogSink db =
    new DatabaseAppender(LogLevel.ERROR, json);

// Wire the chain
console.setNext(file);
file.setNext(db);

// Result:
// DEBUG  ? Console only
// INFO   ? Console only
// WARN   ? Console + File
// ERROR  ? Console + File + DB
// FATAL  ? Console + File + DB
