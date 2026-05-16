package Graphs;

import DataTypes.MyHashMap;

/**
 * VERTEX IN THE GRAPH
 * 
 *A vertex is a dot in the graph. Each vertex stores:
 *An element (the data, e.g., RegionData with colour information)
 *A map of outgoing edges (edges that leave this vertex)
 *A map of incoming edges (edges that arrive at this vertex)
 * 
 * Storing edges in HashMaps gives O(1) average lookup time.
 * 
 * @param <V> Type of element stored in this vertex (e.g., RegionData)
 * @param <E> Type of element stored in edges (e.g., Double weight)
 */
public class Vertex<V, E> {

    private V element;
    private final MyHashMap<Vertex<V, E>, Edge<V, E>> outgoing;
    private final MyHashMap<Vertex<V, E>, Edge<V, E>> incoming;

    public Vertex(V element) {
        this.element  = element;
        this.outgoing = new MyHashMap<>();
        this.incoming = new MyHashMap<>();
    }

    public V                                      getElement()  { return element; }
    public void                                   setElement(V e) { element = e; }
    public MyHashMap<Vertex<V, E>, Edge<V, E>>    getOutgoing() { return outgoing; }
    public MyHashMap<Vertex<V, E>, Edge<V, E>>    getIncoming() { return incoming; }

    @Override
    public String toString() { return element == null ? "null" : element.toString(); }
}