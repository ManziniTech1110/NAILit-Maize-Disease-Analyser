package Graphs;

import DataTypes.MyArrayList;

/**
 * SIMILARITY DETECTOR FOR TWO LEAF GRAPHS
 * 
 * This class compares two leaf images and tells you how similar they are (0% to 100%).
 * 
 * HOW IT WORKS:
 *Get all non background blocks from both images
 *Pair them by position (first block of image A with first block of image B)
 *For each pair, calculate the Euclidean colour distance
 *Convert distance to a similarity percentage (score = 100 × (1 - distance / 300))
 *Average all the scores
 * 
 * WHY IT WORKS: Le block
es are aligned by position (row by row, left to right).
 * If the same leaf is photographed in the same orientation, similar blocks will match up.
 */
public class SimilarityDetector {

    public static final double DEFAULT_THRESHOLD = Config.CLUSTER_THRESHOLD;

    private static final double MAX_DIST = 300.0;

    /**
     * Compares two leaf graphs and returns a similarity percentage.
     * 
     * @param graphA First leaf graph
     * @param graphB Second leaf graph
     * @return Similarity percentage (0 to 100)
     */
    public static double compare(
            AdjacencyMapGraph<RegionData, Double> graphA,
            AdjacencyMapGraph<RegionData, Double> graphB) {

        if (graphA == graphB) return 100.0;

        MyArrayList<RegionData> listA = leafVertices(graphA);
        MyArrayList<RegionData> listB = leafVertices(graphB);

        if (listA.size() == 0 || listB.size() == 0) return 0.0;

        int pairs = Math.min(listA.size(), listB.size());
        double total = 0.0;
        int counted = 0;

        for (int i = 0; i < pairs; i++) {
            RegionData a = listA.get(i);
            RegionData b = listB.get(i);

            double dist  = colorDistance(a, b);
            double score = Math.max(0.0, 100.0 * (1.0 - dist / MAX_DIST));
            total += score;
            counted++;
        }

        return counted == 0 ? 0.0 : total / counted;
    }

    /** Calculates the Euclidean colour distance between two blocks.
     *  distance = √((R1-R2)² + (G1-G2)² + (B1-B2)²)
     *  Lower distance = more similar colours.
     */
    public static double colorDistance(RegionData a, RegionData b) {
        double dr = a.avgR - b.avgR;
        double dg = a.avgG - b.avgG;
        double db = a.avgB - b.avgB;
        return Math.sqrt(dr * dr + dg * dg + db * db);
    }

    /** Determines if two blocks are similar enough to be in the same cluster.
     * 
     * @param a First block
     * @param b Second block
     * @param threshold Maximum colour distance to be considered "similar"
     * @return true if the blocks are similar, false otherwise
     */
    public static boolean isSimilar(RegionData a, RegionData b, double threshold) {
        return colorDistance(a, b) <= threshold;
    }

    /** Calculates the average RGB colour across the entire leaf (non-background blocks only). */
    public static double[] globalMeanRGB(AdjacencyMapGraph<RegionData, Double> graph) {
        double sumR = 0, sumG = 0, sumB = 0;
        int n = 0;
        for (Vertex<RegionData, Double> v : graph.vertices()) {
            RegionData d = v.getElement();
            if (Classifier.isBackground(d.avgR, d.avgG, d.avgB)) continue;
            sumR += d.avgR; sumG += d.avgG; sumB += d.avgB;
            n++;
        }
        if (n == 0) return new double[]{0, 0, 0};
        return new double[]{sumR / n, sumG / n, sumB / n};
    }

    /** Returns all non-background vertices in graph iteration order. */
    private static MyArrayList<RegionData> leafVertices(AdjacencyMapGraph<RegionData, Double> g) {
        MyArrayList<RegionData> list = new MyArrayList<>();
        for (Vertex<RegionData, Double> v : g.vertices()) {
            RegionData d = v.getElement();
            if (!Classifier.isBackground(d.avgR, d.avgG, d.avgB)) list.add(d);
        }
        return list;
    }
}
