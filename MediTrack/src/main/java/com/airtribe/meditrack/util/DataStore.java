package main.java.com.airtribe.meditrack.util;

import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

/**
 * Generic DataStore<T> — in-memory storage with CRUD operations.
 * Demonstrates generics, iterators, and Java 8 streams.
 *
 * @param <T> the type of entity stored
 */
public class DataStore<T> implements Iterable<T> {

    private final Map<String, T> store = new LinkedHashMap<>();
    private final String storeName;

    public DataStore(String storeName) {
        this.storeName = storeName;
        System.out.println("[DataStore] Created store: " + storeName);
    }

    /** Save or update an entity by key. */
    public void save(String id, T entity) {
        store.put(id, entity);
    }

    /** Retrieve by ID; returns Optional. */
    public Optional<T> findById(String id) {
        return Optional.ofNullable(store.get(id));
    }

    /** Returns all entities. */
    public List<T> findAll() {
        return new ArrayList<>(store.values());
    }

    /** Filter with a predicate — uses streams. */
    public List<T> findWhere(Predicate<T> predicate) {
        return store.values().stream()
                .filter(predicate)
                .collect(Collectors.toList());
    }

    /** Delete by ID. Returns true if removed. */
    public boolean delete(String id) {
        return store.remove(id) != null;
    }

    /** Checks existence. */
    public boolean exists(String id) {
        return store.containsKey(id);
    }

    /** Count of stored entities. */
    public int size() { return store.size(); }

    /** Clear all data. */
    public void clear() { store.clear(); }

    public String getStoreName() { return storeName; }

    /** Implement Iterable for for-each support. */
    @Override
    public Iterator<T> iterator() {
        return store.values().iterator();
    }

    /** Sort by comparator and return sorted list. */
    public List<T> findAllSorted(Comparator<T> comparator) {
        return store.values().stream()
                .sorted(comparator)
                .collect(Collectors.toList());
    }

    @Override
    public String toString() {
        return "DataStore[" + storeName + "] size=" + store.size();
    }
}


