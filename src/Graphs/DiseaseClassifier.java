package Graphs;

import DataTypes.MyArrayList;

/**
 * DISEASE CLASSIFIER FOR WHOLE LEAVES
 * 
 * This class takes all clusters from a leaf and calculates:
 * What percentage of the leaf is infected (contamination)
 * Which disease is most common (dominant disease)
 *  A severity label (Mild, Moderate, Severe, etc.)
 * 
 * IMPORTANT RULE: If contamination ≤ 5%, the whole leaf is classified as HEALTHY.
 * This is because agriculture research shows that infections below 5% do not significantly hurt the harvest.
 */
public class DiseaseClassifier {

    /** Contamination threshold below which the whole image is treated as healthy (5%). */
    public static final double HEALTHY_THRESHOLD = 5.0;

    /**
     * Calculates the contamination percentage.
     * 
     * @param clusters All clusters found in the leaf (each cluster is a group of similar-coloured blocks)
     * @return Percentage of leaf blocks that are diseased (0 to 100)
     */
    public static double contaminationPercent(
            MyArrayList<MyArrayList<Vertex<RegionData, Double>>> clusters) {

        int total = 0, diseased = 0;
        for (int i = 0; i < clusters.size(); i++) {
            MyArrayList<Vertex<RegionData, Double>> c = clusters.get(i);
            if (isBackground(c)) continue;
            int sz = c.size();
            total += sz;
            if (!Classifier.HEALTHY.equals(Classifier.classify(c))) diseased += sz;
        }
        return total == 0 ? 0.0 : (diseased / (double) total) * 100.0;
    }

    /**
     * Finds the most common disease in the leaf.
     * 
     * @param clusters All clusters found in the leaf
     * @return The disease code that appears most frequently (or HEALTHY if contamination ≤ 5%)
     */
    public static String dominantDisease(
            MyArrayList<MyArrayList<Vertex<RegionData, Double>>> clusters) {

        if (contaminationPercent(clusters) <= HEALTHY_THRESHOLD) return Classifier.HEALTHY;

        int blightV = 0, rustV = 0, grayV = 0;
        for (int i = 0; i < clusters.size(); i++) {
            MyArrayList<Vertex<RegionData, Double>> c = clusters.get(i);
            if (isBackground(c)) continue;
            int sz = c.size();
            switch (Classifier.classify(c)) {
                case Classifier.NORTHERN_BLIGHT: blightV += sz; break;
                case Classifier.COMMON_RUST:     rustV   += sz; break;
                case Classifier.GRAY_LEAF_SPOT:  grayV   += sz; break;
            }
        }
        if (blightV == 0 && rustV == 0 && grayV == 0) {
        	
        	return Classifier.HEALTHY;
        }
        if (blightV >= rustV && blightV >= grayV)      return Classifier.NORTHERN_BLIGHT;
        if (rustV   >= blightV && rustV >= grayV)      return Classifier.COMMON_RUST;
        return Classifier.GRAY_LEAF_SPOT;
    }

    /**
     * Converts a contamination percentage to a severity label.
     * 
     * @param pct Contamination percentage (0 to 100)
     * @return A label like "No Contamination", "Mild", "Moderate", "Severe", "Critical", or "Extreme"
     */
    public static String severityLabel(double pct) {
        if (pct <= HEALTHY_THRESHOLD) return "No Contamination";
        if (pct < 20) return "Mild";
        if (pct < 40) return "Moderate";
        if (pct < 65) return "Severe";
        if (pct < 85) return "Critical";
        return              "Extreme — Act Immediately";
    }

    /**
     * Checks if a whole cluster is background (should be ignored).
     * 
     * @param cluster The cluster to check
     * @return true if the cluster is background, false if it's leaf tissue
     */
    public static boolean isBackground(MyArrayList<Vertex<RegionData, Double>> cluster) {
        if (cluster == null || cluster.size() == 0) return true;
        double[] rgb = Classifier.averageRGB(cluster);
        return Classifier.isBackground((int) rgb[0], (int) rgb[1], (int) rgb[2]);
    }
}