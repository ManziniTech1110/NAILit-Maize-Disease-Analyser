package Graphs;

/**
 * CONFIGURATION SETTINGS
 * 
 * This file stores all the adjustable parameters for the disease detection system.
 * Changing these values affects how the system behaves.
 * 
 * Think of it as a "settings" file where you can tweak thresholds without changing code.
 */
public final class Config {

    private Config() {}

    /** R+G+B sum below this → pure dark background (shadow, dead pixel). */
    public static final int BG_THRESHOLD_DARK = 60;

    /** R+G+B sum above this → overexposed / white background (sky, white paper). */
    public static final int BG_THRESHOLD_BRIGHT = 720;

    /** Legacy alias for BG_THRESHOLD_DARK. */
    public static final int BG_THRESHOLD = BG_THRESHOLD_DARK;

    /** Default BFS colour-distance threshold for cluster detection.
        Two blocks are considered the same cluster if their colour distance is ≤ this value. */
    public static final double CLUSTER_THRESHOLD = 30.0;

    /** Number of nearest neighbours used in KNN similarity. */
    public static final int KNN_K = 3;

    /**
     * Exponential-decay scale for similarity scoring.
     * dist=0 → 100%, dist=MAX_DIST → ~37%.
     */
    public static final double KNN_MAX_DIST = 20.0;

    /** Pixel-block side length used by ImageSegmenter (4x4 blocks). */
    public static final int BLOCK_SIZE = 4;
}