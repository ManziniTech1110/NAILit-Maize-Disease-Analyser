package DataTypes;

/**
 * CUSTOM MAP INTERFACE
 * 
 * This defines the operations that any map (key-value store) must provide.
 * Map: like a phone book where you look up a name (key) to find a number (value).
 * 
 * @param <K> The type of keys (e.g., String for vertex IDs)
 * @param <V> The type of values (e.g., Vertex objects)
 */
public interface MyMap<K, V> {
    /** Stores a key-value pair. If the key already exists, updates its value. */
    void    put(K key, V value);
    
    /** Retrieves the value for a given key, or null if not found. */
    V       get(K key);
    
    /** Checks if a key exists in the map. */
    boolean containsKey(K key);
    
    /** Removes a key-value pair and returns the value, or null if not found. */
    V       remove(K key);
    
    /** Returns how many key-value pairs are in the map. */
    int     size();
    
    /** Returns true if the map is empty, false otherwise. */
    boolean isEmpty();
    
    /** Returns all values stored in the map (useful for iterating). */
    MyArrayList<V> values();
}