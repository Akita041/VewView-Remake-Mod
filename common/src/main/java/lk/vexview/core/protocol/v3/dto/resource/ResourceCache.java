package lk.vexview.core.protocol.v3.dto.resource;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;

public final class ResourceCache<K, V> implements AutoCloseable {
    private final int maxEntries;
    private final long maxWeight;
    private final Consumer<V> disposer;
    private final ResourceMetrics metrics;
    private final LinkedHashMap<K, Entry<V>> map = new LinkedHashMap<>(16, 0.75f, true);
    private long weight;

    public ResourceCache(int maxEntries, long maxWeight, Consumer<V> disposer, ResourceMetrics metrics) {
        if (maxEntries <= 0 || maxWeight <= 0L) {
            throw new IllegalArgumentException("cache limits must be positive");
        }
        this.maxEntries = maxEntries;
        this.maxWeight = maxWeight;
        this.disposer = Objects.requireNonNull(disposer, "disposer");
        this.metrics = Objects.requireNonNull(metrics, "metrics");
    }

    public synchronized Optional<V> get(K key) {
        Entry<V> entry = this.map.get(key);
        if (entry == null) {
            this.metrics.miss();
            return Optional.empty();
        }
        this.metrics.hit();
        return Optional.of(entry.value());
    }

    public synchronized boolean put(K key, V value, long weight) {
        Objects.requireNonNull(key, "key");
        Objects.requireNonNull(value, "value");
        if (weight <= 0L || weight > this.maxWeight) {
            dispose(value);
            return false;
        }
        Entry<V> existing = this.map.remove(key);
        if (existing != null) {
            this.weight -= existing.weight();
            dispose(existing.value());
        }
        this.map.put(key, new Entry<>(value, weight));
        this.weight += weight;
        Iterator<Map.Entry<K, Entry<V>>> it = this.map.entrySet().iterator();
        while ((this.map.size() > this.maxEntries || this.weight > this.maxWeight) && it.hasNext()) {
            Entry<V> entry = it.next().getValue();
            it.remove();
            this.weight -= entry.weight();
            dispose(entry.value());
        }
        return this.map.containsKey(key);
    }

    public synchronized void clear() {
        for (Entry<V> entry : this.map.values()) {
            dispose(entry.value());
        }
        this.map.clear();
        this.weight = 0L;
    }

    @Override
    public void close() {
        this.clear();
    }

    private void dispose(V value) {
        try {
            this.disposer.accept(value);
        } catch (RuntimeException ignored) {
        }
    }

    private record Entry<V>(V value, long weight) {
    }
}
