package Graphs;

import DataTypes.MyArrayList;

/**
 * DIRECTED GRAPH USING ADJACENCY MAPS
 * 
 * A graph is a collection of vertices (dots) connected by edges (lines).
 * This implementation uses adjacency maps:
 *   - Each vertex stores a map of its outgoing edges (to other vertices)
 *   - And a map of its incoming edges (from other vertices)
 * 
 * ADVANTAGE: Looking up an edge between two vertices is O(1) on average (very fast).
 * 
 * @param <V> The type of data stored in each vertex (e.g., RegionData)
 * @param <E> The type of data stored in each edge (e.g., Double weight)
 */
public class AdjacencyMapGraph<V, E> implements IGraph<V, E> {

    private final MyArrayList<Vertex<V, E>> vertices = new MyArrayList<>();
    private final MyArrayList<Edge<V, E>>   edges    = new MyArrayList<>();

    /** Returns how many vertices are in the graph. */
    @Override public int numVertices() { return vertices.size(); }
    
    /** Returns how many edges are in the graph. */
    @Override public int numEdges()    { return edges.size(); }

    /** Returns all vertices in the graph (so you can loop through them). */
    @Override public Iterable<Vertex<V, E>> vertices() { return vertices; }
    
    /** Returns all edges in the graph. */
    @Override public Iterable<Edge<V, E>>   edges()    { return edges; }

    /**
     * Finds the edge between two vertices.
     * 
     * @param u First vertex
     * @param v Second vertex
     * @return The edge connecting u and v, or null if no edge exists
     */
    @Override
    public Edge<V, E> getEdge(Vertex<V, E> u, Vertex<V, E> v) {
        return u.getOutgoing().get(v);
    }

    /**
     * Returns the two vertices that an edge connects.
     * 
     * @param e The edge
     * @return An array of two vertices [start, end]
     */
    @Override
    @SuppressWarnings("unchecked")
    public Vertex<V, E>[] endVertices(Edge<V, E> e) { return e.getEndpoints(); }

    /**
     * Given a vertex and an edge connected to it, returns the vertex at the other end.
     * 
     * @param v The vertex we know
     * @param e The edge connected to v
     * @return The vertex on the opposite side of the edge
     */
    @Override
    public Vertex<V, E> opposite(Vertex<V, E> v, Edge<V, E> e) {
        Vertex<V, E>[] ep = e.getEndpoints();
        if (ep[0] == v) return ep[1];
        if (ep[1] == v) return ep[0];
        throw new IllegalArgumentException(v + " is not incident to " + e);
    }

    /** Returns how many edges leave this vertex. */
    @Override public int outDegree(Vertex<V, E> v) { return v.getOutgoing().size(); }
    
    /** Returns how many edges enter this vertex. */
    @Override public int inDegree(Vertex<V, E> v)  { return v.getIncoming().size(); }

    /** Returns all edges that leave this vertex. */
    @Override public Iterable<Edge<V, E>> outgoingEdges(Vertex<V, E> v) { return v.getOutgoing().values(); }
    
    /** Returns all edges that enter this vertex. */
    @Override public Iterable<Edge<V, E>> incomingEdges(Vertex<V, E> v) { return v.getIncoming().values(); }

    /**
     * Creates a new vertex in the graph.
     * 
     * @param x The data to store in the vertex (e.g., a RegionData object)
     * @return The newly created vertex
     */
    @Override
    public Vertex<V, E> insertVertex(V x) {
        Vertex<V, E> v = new Vertex<>(x);
        vertices.add(v);
        return v;
    }

    /**
     * Creates a new edge between two vertices.
     * 
     * @param u The starting vertex
     * @param v The ending vertex
     * @param x The data to store in the edge (e.g., colour distance weight)
     * @return The newly created edge
     * @throws IllegalArgumentException if an edge already exists between u and v
     */
    @Override
    public Edge<V, E> insertEdge(Vertex<V, E> u, Vertex<V, E> v, E x) {
        if (getEdge(u, v) != null)
            throw new IllegalArgumentException("Edge already exists between " + u + " and " + v);
        Edge<V, E> e = new Edge<>(u, v, x);
        edges.add(e);
        u.getOutgoing().put(v, e);
        v.getIncoming().put(u, e);
        return e;
    }

    /**
     * Removes a vertex and all edges connected to it.
     * 
     * @param v The vertex to remove
     * @return The removed vertex
     */
    @Override
    public Vertex<V, E> removeVertex(Vertex<V, E> v) {
        MyArrayList<Edge<V, E>> toRemove = new MyArrayList<>();
        for (Edge<V, E> e : v.getOutgoing().values()) toRemove.add(e);
        for (Edge<V, E> e : v.getIncoming().values()) toRemove.add(e);
        for (int i = 0; i < toRemove.size(); i++) removeEdge(toRemove.get(i));

        for (int i = 0; i < vertices.size(); i++)
            if (vertices.get(i) == v) { vertices.remove(i); break; }
        return v;
    }

    /**
     * Removes an edge from the graph.
     * 
     * @param e The edge to remove
     * @return The removed edge
     */
    @Override
    public Edge<V, E> removeEdge(Edge<V, E> e) {
        Vertex<V, E>[] ep = e.getEndpoints();
        ep[0].getOutgoing().remove(ep[1]);
        ep[1].getIncoming().remove(ep[0]);
        for (int i = 0; i < edges.size(); i++)
            if (edges.get(i) == e) { edges.remove(i); break; }
        return e;
    }

    @Override
    public String toString() {
        StringBuilder sb = new StringBuilder("Vertices:\n");
        for (Vertex<V, E> v : vertices) sb.append("  ").append(v).append("\n");
        sb.append("Edges:\n");
        for (Edge<V, E> e : edges) {
            Vertex<V, E>[] ep = e.getEndpoints();
            sb.append("  ").append(ep[0]).append(" -> ").append(ep[1])
              .append(" [").append(e.getElement()).append("]\n");
        }
        return sb.toString();
    }
}