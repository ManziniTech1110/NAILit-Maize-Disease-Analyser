package DataTypes;

/**
 * CUSTOM LIST INTERFACE
 * 
 * This defines the operations that any list implementation must provide.
 * It's like a contract: if you want to be a list, you must have these methods.
 * 
 * We created this so we could easily swap between different list implementations
 * (like MyArrayList, or potentially a linked list in the future).
 * 
 * @param <T> The type of elements stored in the list
 */
public interface MyList<T> extends Iterable<T>{
    /** Adds an item to the end of the list. */
    void    add(T item);
    
    /** Gets the item at the given position (0 = first element). */
    T       get(int index);
    
    /** Returns how many items are in the list. */
    int     size();
    
    /** Checks if the list contains a specific item. */
    boolean contains(T item);
    
    /** Returns true if the list is empty, false otherwise. */
    boolean isEmpty();
}