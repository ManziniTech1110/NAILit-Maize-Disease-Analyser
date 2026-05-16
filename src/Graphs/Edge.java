package Graphs;

/**
 * DIRECTED EDGE IN THE GRAPH
 * 
 * An edge connects two vertices (dots) and has a weight or label.
 * In our system, edges store the colour distance between two adjacent 4x4 blocks.
 * 
 * @param <V> The type of data stored in the vertices
 * @param <E> The type of data stored in the edge (e.g., a Double weight)
 */
public class Edge<V, E> {

    private E element;
    private final Vertex<V, E>[] endpoints;

    /**
     * Creates a new edge between two vertices.
     * 
     * @param u The starting vertex
     * @param v The ending vertex
     * @param element The data to store in this edge (e.g., colour distance)
     */
    @SuppressWarnings("unchecked")
    public Edge(Vertex<V, E> u, Vertex<V, E> v, E element) {
        this.element   = element;
        this.endpoints = (Vertex<V, E>[]) new Vertex[2];
        endpoints[0]   = u;
        endpoints[1]   = v;
    }

    /** Returns the data stored in this edge. */
    public E getElement()                  { return element; }
    
    /** Changes the data stored in this edge. */
    public void setElement(E element)      { this.element = element; }
    
    /** Returns the two vertices that this edge connects. */
    public Vertex<V, E>[] getEndpoints()   { return endpoints; }

    @Override
    public String toString() {
        return "(" + endpoints[0] + " -> " + endpoints[1] + " : " + element + ")";
    }
}