package DataTypes;

/**
 * CUSTOM HASH MAP (like Java's HashMap)
 * 
 * This is a key-value store that allows fast lookups by key.
 * 
 * HOW IT WORKS:
 *   - Array of 19 "buckets" (19 is prime — helps distribute keys evenly)
 *   - Each bucket is a MyArrayList of entries
 *   - When you put a key, hash function determines which bucket to use
 *   - If the key already exists, its value is updated
 *   - If not, a new entry is added to the bucket
 * 
 * This gives O(1) average get/put operations.
 * 
 * @param <K> The type of keys stored in this map
 * @param <V> The type of values stored in this map
 */
public class MyHashMap<K, V> implements MyMap<K, V> {

    public class Entry {
        public K key;
        public V value;

        public Entry(K key, V value) {
            this.key   = key;
            this.value = value;
        }
    }

    private final int capacity;
    private int       size;
    private final MyArrayList<Entry>[] buckets;

    @SuppressWarnings("unchecked")
    public MyHashMap() {
        this.capacity = 19;
        this.size     = 0;
        this.buckets  = (MyArrayList<Entry>[]) new MyArrayList[capacity];
        for (int i = 0; i < capacity; i++) buckets[i] = new MyArrayList<>();
    }

    @Override
    public void put(K key, V value) {
        MyArrayList<Entry> bucket = buckets[hash(key)];
        for (int i = 0; i < bucket.size(); i++) {
            Entry e = bucket.get(i);
            if (keysEqual(e.key, key)) { e.value = value; return; }
        }
        bucket.add(new Entry(key, value));
        size++;
    }

    @Override
    public V get(K key) {
        for (int i = 0; i < buckets[hash(key)].size(); i++) {
            Entry e = buckets[hash(key)].get(i);
            if (keysEqual(e.key, key)) return e.value;
        }
        return null;
    }

    @Override
    public boolean containsKey(K key) {
        for (int i = 0; i < buckets[hash(key)].size(); i++)
            if (keysEqual(buckets[hash(key)].get(i).key, key)) return true;
        return false;
    }

    @Override
    public V remove(K key) {
        MyArrayList<Entry> bucket = buckets[hash(key)];
        for (int i = 0; i < bucket.size(); i++) {
            if (keysEqual(bucket.get(i).key, key)) {
                V val = bucket.get(i).value;
                bucket.remove(i);
                size--;
                return val;
            }
        }
        return null;
    }

    @Override
    public int size()      { return size; }

    @Override
    public boolean isEmpty() { return size == 0; }

    @Override
    public MyArrayList<V> values() {
        MyArrayList<V> result = new MyArrayList<>();
        for (int i = 0; i < capacity; i++)
            for (int j = 0; j < buckets[i].size(); j++)
                result.add(buckets[i].get(j).value);
        return result;
    }

    public MyArrayList<K> keys() {
        MyArrayList<K> result = new MyArrayList<>();
        for (int i = 0; i < capacity; i++)
            for (int j = 0; j < buckets[i].size(); j++)
                result.add(buckets[i].get(j).key);
        return result;
    }

    private int hash(K key) {
        return key == null ? 0 : Math.abs(key.hashCode()) % capacity;
    }

    private boolean keysEqual(K a, K b) {
        return a == null ? b == null : a.equals(b);
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (int i = 0; i < capacity; i++)
            for (int j = 0; j < buckets[i].size(); j++) {
                Entry e = buckets[i].get(j);
                if (!first) sb.append(", ");
                sb.append(e.key).append("=").append(e.value);
                first = false;
            }
        return sb.append("}").toString();
    }
}