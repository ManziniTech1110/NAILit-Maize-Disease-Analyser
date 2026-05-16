package Graphs;

/**
 * GRAPH ADT INTERFACE
 * 
 * This defines the standard operations that any graph must support.
 * It's like a contract: if a class implements IGraph, it must provide all these methods.
 * 
 * The graph has vertices (dots) connected by directed edges (arrows).
 * 
 * @param <V> Type of data stored in vertices
 * @param <E> Type of data stored in edges
 */
public interface IGraph<V, E> {

    /** Returns the number of vertices in the graph. */
    int numVertices();
    
    /** Returns all vertices in the graph (so you can loop through them). */
    Iterable<Vertex<V, E>> vertices();

    /** Returns the number of edges in the graph. */
    int numEdges();
    
    /** Returns all edges in the graph. */
    Iterable<Edge<V, E>> edges();

    /** Finds the edge between two vertices, or null if no edge exists. */
    Edge<V, E> getEdge(Vertex<V, E> u, Vertex<V, E> v);
    
    /** Returns the two vertices that an edge connects. */
    Vertex<V, E>[] endVertices(Edge<V, E> e);
    
    /** Given a vertex and an edge connected to it, returns the vertex at the other end. */
    Vertex<V, E> opposite(Vertex<V, E> v, Edge<V, E> e);

    /** Counts how many edges leave this vertex. */
    int outDegree(Vertex<V, E> v);
    
    /** Counts how many edges enter this vertex. */
    int inDegree(Vertex<V, E> v);

    /** Returns all edges that leave this vertex. */
    Iterable<Edge<V, E>> outgoingEdges(Vertex<V, E> v);
    
    /** Returns all edges that enter this vertex. */
    Iterable<Edge<V, E>> incomingEdges(Vertex<V, E> v);

    /** Creates a new vertex with the given data and adds it to the graph. */
    Vertex<V, E> insertVertex(V x);
    
    /** Creates a new edge from u to v with the given data and adds it to the graph. */
    Edge<V, E> insertEdge(Vertex<V, E> u, Vertex<V, E> v, E x);
    
    /** Removes a vertex and all edges connected to it. */
    Vertex<V, E> removeVertex(Vertex<V, E> v);
    
    /** Removes an edge from the graph. */
    Edge<V, E> removeEdge(Edge<V, E> e);
}