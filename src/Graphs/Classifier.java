package Graphs;

import DataTypes.MyArrayList;

/**
 * COLOUR BASED DISEASE CLASSIFIER WITH SEASONAL AWARENESS
 * 
 * This is the "brain" that decides what disease a leaf cluster has.
 * It looks at the average Red, Green, Blue values and applies simple rules.
 * 
 * HOW IT WORKS:
 *   1. Too dark, too bright, or grey blocks → BACKGROUND (ignored)
 *   2. More green than red and blue → HEALTHY
 *   3. Red dominates, blue very low → COMMON RUST
 *   4. Yellow-brown (green slightly above red, blue much lower) → NORTHERN LEAF BLIGHT
 *   5. All colours close together (greyish) → GRAY LEAF SPOT
 * 
 * SEASONAL AWARENESS:
 *   - Summer/Spring: Normal green expectations
 *   - Autumn: Lower green threshold (yellow-green is natural, not disease)
 *   - Winter: Dormant leaves not flagged as diseased
 */
public class Classifier {

    public static final String HEALTHY         = "HEALTHY";
    public static final String NORTHERN_BLIGHT = "NORTHERN_LEAF_BLIGHT";
    public static final String COMMON_RUST     = "COMMON_RUST";
    public static final String GRAY_LEAF_SPOT  = "GRAY_LEAF_SPOT";
    
    public static final String SEASON_SUMMER = "SUMMER";
    public static final String SEASON_AUTUMN = "AUTUMN";
    public static final String SEASON_SPRING = "SPRING";
    public static final String SEASON_WINTER = "WINTER";
    
    private static String currentSeason = SEASON_SUMMER;
    
    /**
     * Changes the current season for more accurate classification.
     * This affects how the system interprets yellow-green colours.
     * 
     * @param season Use SEASON_SUMMER, SEASON_AUTUMN, SEASON_SPRING, or SEASON_WINTER
     */
    public static void setSeason(String season) {
        if (season.equals(SEASON_SUMMER) || season.equals(SEASON_AUTUMN) ||
            season.equals(SEASON_SPRING) || season.equals(SEASON_WINTER)) {
            currentSeason = season;
            System.out.println("[Classifier] Season set to: " + season);
        }
    }
    
    /** Returns the currently selected season. */
    public static String getCurrentSeason() {
        return currentSeason;
    }

    /**
     * Classifies a whole cluster of leaf blocks (multiple 4x4 squares grouped together).
     * 
     * @param cluster A list of vertices (leaf blocks) that are connected and have similar colours
     * @return The disease code (HEALTHY, NORTHERN_BLIGHT, COMMON_RUST, or GRAY_LEAF_SPOT)
     */
    public static String classify(MyArrayList<Vertex<RegionData, Double>> cluster) {
        if (cluster == null || cluster.size() == 0) return HEALTHY;
        double[] rgb = averageRGB(cluster);
        return classifyRGB((int) rgb[0], (int) rgb[1], (int) rgb[2]);
    }

    /**
     * Classifies a single RGB colour value.
     * This is where the actual rules live.
     * 
     * @param R Red value (0-255)
     * @param G Green value (0-255)
     * @param B Blue value (0-255)
     * @return The disease code
     */
    public static String classifyRGB(int R, int G, int B) {
        if (R < 0 || G < 0 || B < 0) return HEALTHY;

        if (isBackground(R, G, B)) return HEALTHY;

        int healthyGreenMargin = 15;
        int healthyBlueMargin = 15;
        
        if (currentSeason.equals(SEASON_AUTUMN)) {
            healthyGreenMargin = 5;
            healthyBlueMargin = 5;
        } else if (currentSeason.equals(SEASON_SPRING)) {
            healthyGreenMargin = 10;
            healthyBlueMargin = 10;
        } else if (currentSeason.equals(SEASON_WINTER)) {
            healthyGreenMargin = 8;
            healthyBlueMargin = 8;
        }
        
        if (G > R + healthyGreenMargin && G > B + healthyBlueMargin) {
            if (currentSeason.equals(SEASON_AUTUMN)) {
                return HEALTHY;
            }
            return HEALTHY;
        }

        if (R > G && R > B + 20 && B < 100) return COMMON_RUST;

        if (G >= R && G - R < 35 && B < G - 20) return NORTHERN_BLIGHT;

        int spread = Math.max(R, Math.max(G, B)) - Math.min(R, Math.min(G, B));
        if (spread < 40 && G > 50) return GRAY_LEAF_SPOT;
        
        if (currentSeason.equals(SEASON_WINTER) && (R + G + B) < 120) {
            return HEALTHY;
        }

        return HEALTHY;
    }

    /**
     * Determines if a block is background (soil, sky, shadow, etc.) and should be ignored.
     * 
     * @param R Red value
     * @param G Green value
     * @param B Blue value
     * @return true if the block is background, false if it is leaf tissue
     */
    public static boolean isBackground(int R, int G, int B) {
        int brightness = R + G + B;
        if (brightness < Config.BG_THRESHOLD_DARK) return true;
        if (brightness > Config.BG_THRESHOLD_BRIGHT) return true;
        int spread = Math.max(R, Math.max(G, B)) - Math.min(R, Math.min(G, B));
        if (spread < 25 && brightness > 150) return true;
        return false;
    }

    /**
     * Calculates the average RGB colour of all blocks in a cluster.
     * 
     * @param cluster The cluster to analyse
     * @return An array [average Red, average Green, average Blue]
     */
    public static double[] averageRGB(MyArrayList<Vertex<RegionData, Double>> cluster) {
        double sumR = 0, sumG = 0, sumB = 0;
        int n = cluster.size();
        for (int i = 0; i < n; i++) {
            RegionData d = cluster.get(i).getElement();
            sumR += d.avgR;
            sumG += d.avgG;
            sumB += d.avgB;
        }
        return new double[]{sumR / n, sumG / n, sumB / n};
    }

    /**
     * Converts a disease code to a human-readable name.
     * 
     * @param code The disease code (e.g., "NORTHERN_LEAF_BLIGHT")
     * @return A readable name (e.g., "Northern Leaf Blight")
     */
    public static String displayName(String code) {
        switch (code) {
            case HEALTHY:         return "Healthy";
            case NORTHERN_BLIGHT: return "Northern Leaf Blight";
            case COMMON_RUST:     return "Common Rust";
            case GRAY_LEAF_SPOT:  return "Gray Leaf Spot";
            default:              return "Unknown";
        }
    }

    /**
     * Returns a hex colour code for a disease type (used for UI styling).
     * 
     * @param code The disease code
     * @return A hex colour string (e.g., "#27ae60" for green)
     */
    public static String colourHex(String code) {
        switch (code) {
            case HEALTHY:         return "#27ae60";
            case NORTHERN_BLIGHT: return "#935116";
            case COMMON_RUST:     return "#cb4335";
            case GRAY_LEAF_SPOT:  return "#717d7e";
            default:              return "#2c3e50";
        }
    }
}
