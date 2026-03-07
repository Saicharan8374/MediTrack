package main.java.com.airtribe.meditrack.interfaces;

import java.util.List;

/**
 * Generic search interface implemented by searchable entities.
 *
 * @param <T> the type returned by search operations
 */
public interface Searchable<T> {

    /**
     * Search by unique identifier.
     */
    T searchById(String id);

    /**
     * Search by name (partial match supported).
     */
    List<T> searchByName(String name);

    /**
     * Default: search by age — override when applicable.
     */
    default List<T> searchByAge(int age) {
        throw new UnsupportedOperationException("searchByAge not implemented for this type.");
    }
}