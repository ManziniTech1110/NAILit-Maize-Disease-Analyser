package Graphs;

/**
 * SINGLE PIXEL REPRESENTATION
 * 
 * This class stores the colour and position of one pixel from the original image.
 * It's a simple data container with no logic.
 * 
 * Fields are final because pixel colours never change after creation.
 */
public class PixelNode {

    private final int r, g, b;
    private final int x, y;

    /**
     * Creates a new pixel node.
     * 
     * @param r Red channel (0 to 255)
     * @param g Green channel (0 to 255)
     * @param b Blue channel (0 to 255)
     * @param x Column position (pixels from left edge)
     * @param y Row position (pixels from top edge)
     */
    public PixelNode(int r, int g, int b, int x, int y) {
        this.r = r;  this.g = g;  this.b = b;
        this.x = x;  this.y = y;
    }

    public int getR() { return r; }
    public int getG() { return g; }
    public int getB() { return b; }
    public int getX() { return x; }
    public int getY() { return y; }

    @Override
    public String toString() {
        return String.format("Pixel(%d,%d)[R=%d G=%d B=%d]", x, y, r, g, b);
    }
}