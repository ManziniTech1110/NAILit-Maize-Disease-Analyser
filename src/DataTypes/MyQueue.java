package DataTypes;

/**
 * CIRCULAR ARRAY QUEUE
 * 
 * A queue is a "first in, first out" data structure.
 * Like a line at the supermarket: the first person in line is the first to be served.
 * 
 * WHY CIRCULAR ARRAY?
 *   - Normal array: removing from the front requires shifting all elements (slow)
 *   - Circular array: just move the "head" pointer (fast, O(1))
 * 
 * HOW IT WORKS:
 *   - head: index of the front element
 *   - tail: index where the next element will be added
 *   - When head or tail reaches the end of the array, it wraps around to the start
 *   - When the array is full, it doubles in size (grow)
 * 
 * This is used in BFS to process vertices in the order they are discovered.
 */
public class MyQueue<T> {

    private T[] array;
    private int head, tail, size;

    @SuppressWarnings("unchecked")
    public MyQueue(int initialCapacity) {
        array = (T[]) new Object[initialCapacity];
        head = tail = size = 0;
    }

    public MyQueue() { this(32); }

    /** Adds an item to the back of the queue. */
    public void enqueue(T item) {
        if (size == array.length) grow();
        array[tail] = item;
        tail = (tail + 1) % array.length;
        size++;
    }

    /** Removes and returns the item at the front of the queue. */
    public T dequeue() {
        if (size == 0) throw new java.util.NoSuchElementException("Queue is empty");
        T item = array[head];
        array[head] = null;
        head = (head + 1) % array.length;
        size--;
        return item;
    }

    /** Returns true if the queue is empty. */
    public boolean isEmpty() { return size == 0; }
    
    /** Returns how many items are in the queue. */
    public int size()        { return size; }

    /** Doubles the array size and re-arranges elements so they are contiguous. */
    @SuppressWarnings("unchecked")
    private void grow() {
        T[] bigger = (T[]) new Object[array.length * 2];
        for (int i = 0; i < size; i++) bigger[i] = array[(head + i) % array.length];
        array = bigger;
        head  = 0;
        tail  = size;
    }
}