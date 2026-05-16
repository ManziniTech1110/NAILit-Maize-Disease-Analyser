package Graphs;

import DataTypes.MyArrayList;
import DataTypes.MyHashMap;
import DataTypes.MyQueue;

/**
 * GRAPH ANALYSIS UTILITIES
 * 
 * This class provides two important functions:
 *   1. BFS (Breadth_First Search)  traverses the graph starting from a vertex
 *   2. detectClusters  groups  connected vertices that have similar colours
 * 
 * These are used to find disease patches (clusters of similar-coloured blocks).
 */
public class GraphAnalyzer {

    /**
     * Performs Breadth-First Search from a starting vertex.
     * 
     * BFS explores the graph layer by layer, like ripples in a pond.
     * It visits all vertices reachable from the start.
     * 
     * @param g     The graph to search
     * @param start The vertex to start from
     * @return A list of vertices in the order they were visited (BFS order)
     */
    public static <V, E> MyArrayList<Vertex<V, E>> BFS(
            AdjacencyMapGraph<V, E> g, Vertex<V, E> start) {

        MyArrayList<Vertex<V, E>> visited = new MyArrayList<>();
        MyHashMap<Vertex<V,E>, Boolean>    seen    = new MyHashMap<>();
        MyQueue<Vertex<V, E>>     queue   = new MyQueue<>();

        seen.put(start,true);
        queue.enqueue(start);

        while (!queue.isEmpty()) {
            Vertex<V, E> u = queue.dequeue();
            visited.add(u);
            for (Edge<V, E> e : g.outgoingEdges(u)) {
                Vertex<V, E> v = g.opposite(u, e);
              if(!seen.containsKey(v)) {
            	  seen.put(v, true);
            	  queue.enqueue(v);
              }
            }
        }
        return visited;
    }

    /**
     * Groups graph vertices into colour-homogeneous clusters.
     * 
     * This is how we find disease patches.
     * Two adjacent vertices belong to the same cluster ONLY if their colour distance
     * is less than the threshold (meaning they look similar).
     * 
     * @param g         The graph of leaf blocks
     * @param threshold Maximum colour distance to consider two blocks "similar"
     * @return A list of clusters, where each cluster is a list of vertices
     */
    public static MyArrayList<MyArrayList<Vertex<RegionData, Double>>> detectClusters(
            AdjacencyMapGraph<RegionData, Double> g, double threshold) {

        MyArrayList<MyArrayList<Vertex<RegionData, Double>>> regions = new MyArrayList<>();
        MyHashMap<Vertex<RegionData, Double>,Boolean>                   visited = new MyHashMap<>();

        for (Vertex<RegionData, Double> start : g.vertices()) {
            if (visited.containsKey(start)) continue;

            MyArrayList<Vertex<RegionData, Double>> region = new MyArrayList<>();
            MyQueue<Vertex<RegionData, Double>>     queue  = new MyQueue<>();

            visited.put(start,true);
            queue.enqueue(start);

            while (!queue.isEmpty()) {
                Vertex<RegionData, Double> u = queue.dequeue();
                region.add(u);

                for (Edge<RegionData, Double> e : g.outgoingEdges(u)) {
                    Vertex<RegionData, Double> v = g.opposite(u, e);
                    if (!visited.containsKey(v) &&
                            SimilarityDetector.isSimilar(
                                    u.getElement(), v.getElement(), threshold)) {
                        visited.put(v,true);
                        queue.enqueue(v);
                    }
                }
            }
            regions.add(region);
        }
        return regions;
    }
}
