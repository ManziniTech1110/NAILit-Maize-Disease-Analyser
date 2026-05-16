package Graphs;

import DataTypes.MyArrayList;

/**
 * LEAF ANALYSER
 * 
 * This class analyses a leaf graph and produces a complete report including:
 *Contamination percentage
 *Dominant disease
 *Severity label (Mild, Moderate, Severe, etc.)
 *Per-disease mean RGB colours
 *95% confidence intervals for each colour channel
 *Treatment recommendations
 * 
 * The confidence interval calculation (mean ± 1.96 × σ / √n) is a standard statistical method.
 * It tells us: "We are 95% sure the true average colour lies within this range."
 */
public class LeafAnalyser {

    private final AdjacencyMapGraph<RegionData, Double> graph;
    private final MyArrayList<MyArrayList<Vertex<RegionData, Double>>> clusters;

    public LeafAnalyser(AdjacencyMapGraph<RegionData, Double> graph, double threshold) {
        this.graph    = graph;
        this.clusters = GraphAnalyzer.detectClusters(graph, threshold);
    }

    public LeafAnalyser(AdjacencyMapGraph<RegionData, Double> graph) {
        this(graph, Config.CLUSTER_THRESHOLD);
    }

    /** Returns the contamination percentage (0-100) for this leaf. */
    public double contaminationPercent() {
        return DiseaseClassifier.contaminationPercent(clusters);
    }

    /** Returns the most common disease in this leaf. */
    public String dominantDisease() {
        return DiseaseClassifier.dominantDisease(clusters);
    }

    /** Returns a severity label based on contamination percentage. */
    public String severityLabel() {
        return DiseaseClassifier.severityLabel(contaminationPercent());
    }

    /** Returns the average RGB colour across the entire leaf (non-background blocks only). */
    public double[] graphMeanRGB() {
        return SimilarityDetector.globalMeanRGB(graph);
    }

    /** Returns all clusters found in this leaf. */
    public MyArrayList<MyArrayList<Vertex<RegionData, Double>>> getClusters() {
        return clusters;
    }

    /** Returns how many clusters were found. */
    public int clusterCount() { return clusters.size(); }

    /**
     * Builds a complete analysis report for this leaf.
     * 
     * This is the main method that computes everything:
     *   - Contamination % and dominant disease
     *   - Per-disease mean RGB
     *   - Per-disease block counts
     *   - 95% confidence intervals on RGB channels
     *   - Treatment recommendations
     * 
     * @return An AnalysisReport object containing all the data
     */
    public AnalysisReport buildReport() {
        double   pct     = contaminationPercent();
        String   disease = dominantDisease();
        double[] mean    = graphMeanRGB();
        int      total   = countLeafBlocks();
        int      diseased = countDiseasedBlocks();

        double[][] acc  = new double[4][4];
        double[][] ssR  = new double[4][1];
        double[][] ssG  = new double[4][1];
        double[][] ssB  = new double[4][1];

        for (int i = 0; i < clusters.size(); i++) {
            MyArrayList<Vertex<RegionData, Double>> c = clusters.get(i);
            if (DiseaseClassifier.isBackground(c)) continue;
            int di = diseaseIdx(Classifier.classify(c));
            for (int j = 0; j < c.size(); j++) {
                RegionData d = c.get(j).getElement();
                if (Classifier.isBackground(d.avgR, d.avgG, d.avgB)) continue;
                acc[di][0] += d.avgR;
                acc[di][1] += d.avgG;
                acc[di][2] += d.avgB;
                acc[di][3]++;
            }
        }

        double[][] means = new double[4][3];
        for (int i = 0; i < 4; i++) {
            if (acc[i][3] > 0) {
                means[i][0] = acc[i][0] / acc[i][3];
                means[i][1] = acc[i][1] / acc[i][3];
                means[i][2] = acc[i][2] / acc[i][3];
            }
        }

        double[][] sumSqDev = new double[4][3];
        for (int i = 0; i < clusters.size(); i++) {
            MyArrayList<Vertex<RegionData, Double>> c = clusters.get(i);
            if (DiseaseClassifier.isBackground(c)) continue;
            int di = diseaseIdx(Classifier.classify(c));
            for (int j = 0; j < c.size(); j++) {
                RegionData d = c.get(j).getElement();
                if (Classifier.isBackground(d.avgR, d.avgG, d.avgB)) continue;
                sumSqDev[di][0] += (d.avgR - means[di][0]) * (d.avgR - means[di][0]);
                sumSqDev[di][1] += (d.avgG - means[di][1]) * (d.avgG - means[di][1]);
                sumSqDev[di][2] += (d.avgB - means[di][2]) * (d.avgB - means[di][2]);
            }
        }

        double[][] stdDev = new double[4][3];
        double[][] ciMargin = new double[4][3];
        int[]      blocksByDisease = new int[4];
        for (int i = 0; i < 4; i++) {
            blocksByDisease[i] = (int) acc[i][3];
            if (acc[i][3] > 1) {
                for (int ch = 0; ch < 3; ch++) {
                    stdDev[i][ch]    = Math.sqrt(sumSqDev[i][ch] / acc[i][3]);
                    ciMargin[i][ch]  = 1.96 * stdDev[i][ch] / Math.sqrt(acc[i][3]);
                }
            }
        }

        String[] recs = Recommendations.recommend(disease, pct);

        return new AnalysisReport(pct, disease, DiseaseClassifier.severityLabel(pct),
                mean[0], mean[1], mean[2],
                total, diseased,
                means, stdDev, ciMargin, blocksByDisease, recs);
    }

    private int countLeafBlocks() {
        int n = 0;
        for (Vertex<RegionData, Double> v : graph.vertices()) {
            RegionData d = v.getElement();
            if (!Classifier.isBackground(d.avgR, d.avgG, d.avgB)) n++;
        }
        return n;
    }

    private int countDiseasedBlocks() {
        int n = 0;
        for (int i = 0; i < clusters.size(); i++) {
            MyArrayList<Vertex<RegionData, Double>> c = clusters.get(i);
            if (DiseaseClassifier.isBackground(c)) continue;
            if (!Classifier.HEALTHY.equals(Classifier.classify(c))) n += c.size();
        }
        return n;
    }

    private static int diseaseIdx(String label) {
        switch (label) {
            case Classifier.NORTHERN_BLIGHT: return 1;
            case Classifier.COMMON_RUST:     return 2;
            case Classifier.GRAY_LEAF_SPOT:  return 3;
            default:                          return 0;
        }
    }

    /**
     * ANALYSIS REPORT DATA CLASS
     * 
     * This simple container holds all the results from analysing one leaf.
     * It's just a bundle of data with no methods (except the constructor).
     */
    public static class AnalysisReport {

        public final double   contaminationPercent;
        public final String   dominantDisease;
        public final String   severityLabel;
        public final double   meanR, meanG, meanB;
        public final int      totalBlocks, diseasedBlocks;

        public final double[][] meanRGBByDisease;
        public final double[][] stdDevByDisease;
        public final double[][] ciMarginByDisease;
        public final int[] blocksByDisease;
        public final String[] recommendations;

        public AnalysisReport(double pct, String disease, String severity,
                              double r, double g, double b,
                              int total, int diseased,
                              double[][] meansByDis, double[][] stdDev,
                              double[][] ciMargin, int[] blocksByDis,
                              String[] recs) {
            this.contaminationPercent = pct;
            this.dominantDisease      = disease;
            this.severityLabel        = severity;
            this.meanR = r; this.meanG = g; this.meanB = b;
            this.totalBlocks          = total;
            this.diseasedBlocks       = diseased;
            this.meanRGBByDisease     = meansByDis;
            this.stdDevByDisease      = stdDev;
            this.ciMarginByDisease    = ciMargin;
            this.blocksByDisease      = blocksByDis;
            this.recommendations      = recs;
        }
    }
}