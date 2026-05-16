package DataTypes;

import java.util.Iterator;
import java.util.NoSuchElementException;

/**
 * CUSTOM DYNAMIC ARRAY (like Java's ArrayList)
 * 
 * This is a resizable array that grows automatically when it gets full.
 * 
 * HOW IT WORKS:
 *   - Starts with capacity 20
 *   - When full, creates a new array of double the size
 *   - Copies all elements to the new array
 *   - Continues adding elements
 * 
 * This gives O(1) amortized add operations (most adds are fast, occasional resize is slower).
 * 
 * @param <T> The type of elements stored in this list
 */
public class MyArrayList<T> implements MyList<T> {

    private int size;
    private int capacity;
    private T[] array;

    @SuppressWarnings("unchecked")
    public MyArrayList() {
        this.capacity = 20;
        this.size     = 0;
        this.array    = (T[]) new Object[capacity];
    }

    @Override
    public void add(T item) {
        if (size == capacity) resize();
        array[size++] = item;
    }

    @Override
    public T get(int index) {
        checkIndex(index);
        return array[index];
    }

    @Override
    public int size() { return size; }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public boolean contains(T item) {
        for (int i = 0; i < size; i++) {
            if (item == null ? array[i] == null : item.equals(array[i])) return true;
        }
        return false;
    }

    /**
     * Removes the element at the given index and shifts all following elements left.
     * 
     * @param index The position to remove (0 to size-1)
     * @return The element that was removed
     */
    public T remove(int index) {
        checkIndex(index);
        T removed = array[index];
        for (int i = index; i < size - 1; i++) array[i] = array[i + 1];
        array[--size] = null;
        return removed;
    }

    /** Removes the first element (index 0) — used for queue operations. */
    public T removeFirst() { return remove(0); }

    @Override
    public Iterator<T> iterator() {
        return new Iterator<T>() {
            private int cursor = 0;

            @Override public boolean hasNext() { return cursor < size; }

            @Override public T next() {
                if (!hasNext()) throw new NoSuchElementException();
                return array[cursor++];
            }
        };
    }

    /** Doubles the array capacity and copies all elements to the new array. */
    @SuppressWarnings("unchecked")
    private void resize() {
        capacity *= 2;
        T[] bigger = (T[]) new Object[capacity];
        for (int i = 0; i < size; i++) bigger[i] = array[i];
        array = bigger;
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size)
            throw new IndexOutOfBoundsException("Index " + index + " out of bounds for size " + size);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < size; i++) {
            sb.append(array[i]);
            if (i < size - 1) sb.append(", ");
        }
        return sb.append("]").toString();
    }
}