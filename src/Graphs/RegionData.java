package Graphs;

/**
 * DATA STORED IN EACH VERTEX (4x4 BLOCK)
 * 
 * This class holds the colour information for one 4x4 block of pixels:
 *The average Red, Green, Blue values across all 16 pixels
 *The centre coordinates of the block in the original image
 * 
 * Fields are package visible (no getters/setters) for performance,
 * because the ImageSegmenter accesses them directly.
 * This is normal for small data containers in performance-critical code.
 */
public class RegionData {

    /** Mean red channel for this block [0, 255]. */
    int avgR;

    /** Mean green channel for this block [0, 255]. */
    int avgG;

    /** Mean blue channel for this block [0, 255]. */
    int avgB;

    /** X-coordinate of the block centre (pixels from left edge). */
    double centroidX;

    /** Y-coordinate of the block centre (pixels from top edge). */
    double centroidY;

    /** No-arg constructor used by ImageSegmenter. */
    public RegionData() {}

    /**
     * Full constructor for manual creation.
     * 
     * @param avgR      mean red
     * @param avgG      mean green
     * @param avgB      mean blue
     * @param centroidX horizontal centre of the block
     * @param centroidY vertical centre of the block
     */
    public RegionData(int avgR, int avgG, int avgB, double centroidX, double centroidY) {
        this.avgR      = avgR;
        this.avgG      = avgG;
        this.avgB      = avgB;
        this.centroidX = centroidX;
        this.centroidY = centroidY;
    }

    public int    getAvgR()       { return avgR; }
    public int    getAvgG()      { return avgG; }
    public int    getAvgB()      { return avgB; }
    public double getCentroidX() { return centroidX; }
    public double getCentroidY() { return centroidY; }

    public void setAvgR(int r)      { this.avgR = r; }
    public void setAvgG(int g)      { this.avgG = g; }
    public void setAvgB(int b)      { this.avgB = b; }

    @Override
    public String toString() {
        return String.format("Region[R=%d G=%d B=%d @ (%.1f,%.1f)]",
                avgR, avgG, avgB, centroidX, centroidY);
    }
}