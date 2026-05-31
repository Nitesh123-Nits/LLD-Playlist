public enum EvictionPolicy {
    LRU, LFU, FIFO, RANDOM, TTL_BASED
}
public enum CacheStatus {
    HIT, MISS, EVICTED, EXPIRED
}

public class CacheEntry<K, V> {
    private final K              key;
    private final V              value;
    private final Instant        createdAt;
    private volatile Instant    lastAccessed;
    private volatile int         frequency;
    private final Instant        expiresAt; // null = no TTL

    public boolean isExpired() {
        return expiresAt != null
            && Instant.now().isAfter(expiresAt);
    }

    public void recordAccess() {
        lastAccessed = Instant.now();
        frequency++;
    }
}

public class CacheException
    extends RuntimeException {}

public class KeyNotFoundException
    extends CacheException {
    public KeyNotFoundException(Object key) {
        super("Key not found: " + key);
    }
}

public interface ICacheStorage<K, V> {
    void    put(K key, CacheEntry<K,V> entry);
    Optional<CacheEntry<K,V>> get(K key);
    void    remove(K key);
    int     size();
    Set<K>  keys();
    void    clear();
}

// LinkedHashMap with accessOrder=true
public class LRUStorage<K,V>
    implements ICacheStorage<K,V> {

    private final int capacity;
    private final LinkedHashMap<
        K, CacheEntry<K,V>> store;

    public LRUStorage(int cap) {
        capacity = cap;
        store = new LinkedHashMap<>(
            cap, 0.75f, true) {
            @Override
            protected boolean removeEldestEntry(
                    Map.Entry<K,?> e) {
                return size() > capacity;
            }
        };
    }
}

public interface IEvictionStrategy<K,V> {
    /** Return the key to evict */
    K evict(Map<K, CacheEntry<K,V>> entries);
}

// LFU — evict minimum frequency entry
public class LFUEvictionStrategy<K,V>
    implements IEvictionStrategy<K,V> {
    public K evict(
            Map<K, CacheEntry<K,V>> map) {
        return map.entrySet().stream()
            .min(Comparator.comparingInt(
                e -> e.getValue()
                      .getFrequency()))
            .map(Map.Entry::getKey)
            .orElseThrow();
    }
}

// Factory creates strategy from enum
public class EvictionStrategyFactory {
    public static <K,V>
        IEvictionStrategy<K,V>
        create(EvictionPolicy policy) {
        return switch (policy) {
            case LRU  -> new LRUEvictionStrategy<>();
            case LFU  -> new LFUEvictionStrategy<>();
            case FIFO -> new FIFOEvictionStrategy<>();
            default   -> new RandomEvictionStrategy<>();
        };
    }
}

public class CacheManager<K, V> {
    private final ICacheStorage<K,V>    store;
    private final IEvictionStrategy<K,V> eviction;
    private final ReadWriteLock          lock
        = new ReentrantReadWriteLock();
    private final int                   capacity;

    public Optional<V> get(K key) {
        lock.readLock().lock();
        try {
            return store.get(key)
                .filter(e -> !e.isExpired())
                .map(e -> {
                    e.recordAccess();
                    stats.recordHit();
                    return e.getValue();
                });
        } finally { lock.readLock().unlock(); }
    }

    public void put(K key, V val) {
        lock.writeLock().lock();
        try {
            if (store.size() >= capacity) {
                K victim = eviction.evict(
                    store.asMap());
                store.remove(victim);
                stats.recordEviction();
            }
            store.put(key,
                new CacheEntry<>(key, val));
        } finally { lock.writeLock().unlock(); }
    }
}

public class Cache<K, V> {
    private final CacheManager<K,V> mgr;

    public Optional<V> get(K key) {
        return mgr.get(key);
    }
    public void put(K key, V value) {
        mgr.put(key, value);
    }
    public void put(K key, V value,
            long ttlSeconds) {
        mgr.putWithTTL(key, value, ttlSeconds);
    }
    public void evict(K key) {
        mgr.remove(key);
    }
    public CacheStats getStats() {
        return mgr.getStats();
    }
}

// Builder pattern for construction:
Cache<String, Object> cache =
    CacheBuilder.<String, Object>newBuilder()
        .capacity(1000)
        .evictionPolicy(EvictionPolicy.LRU)
        .defaultTtl(300)
        .build();

cache.put("user:42", userObj);
cache.put("session:abc", session, 1800);
Optional<Object> u = cache.get("user:42");
