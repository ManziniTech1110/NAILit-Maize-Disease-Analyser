package Graphs;

import DataTypes.MyArrayList;
import java.awt.image.BufferedImage;

/**
 * IMAGE TO GRAPH CONVERTER
 * 
 * This class takes a grid of pixels (the photo) and converts it into a graph.
 * 
 * PROCESS:
 *   1. Group pixels into 4x4 blocks (each block becomes one vertex)
 *   2. Calculate the average Red, Green, Blue for each block
 *   3. Store that average in a RegionData object
 *   4. Create a vertex for each block with that RegionData
 *   5. Add edges between neighbouring blocks (right and below) with weight = colour distance
 * 
 * WHY 4x4 BLOCKS? Balances speed and accuracy. 1x1 would be too slow (millions of vertices).
 * 4x4 gives enough detail to see lesions but keeps the graph manageable (~62,000 vertices for a 1000x1000 image).
 */
public class ImageSegmenter {

    public static final int BLOCK_SIZE = 4;

    /**
     * Builds a graph from a grid of pixels.
     * 
     * @param pixels 2D array of PixelNodes (each pixel knows its colour and position)
     * @return A graph where each vertex is a 4x4 block of pixels
     */
    public AdjacencyMapGraph<RegionData, Double> buildGraph(PixelNode[][] pixels) {
        int height = pixels.length;
        int width  = pixels[0].length;
        int rows   = height / BLOCK_SIZE;
        int cols   = width  / BLOCK_SIZE;

        AdjacencyMapGraph<RegionData, Double> graph = new AdjacencyMapGraph<>();

        @SuppressWarnings("unchecked")
        Vertex<RegionData, Double>[][] verts = new Vertex[rows][cols];

        for (int br = 0; br < rows; br++) {
            for (int bc = 0; bc < cols; bc++) {
                int startRow = br * BLOCK_SIZE;
                int startCol = bc * BLOCK_SIZE;
                long sumR = 0, sumG = 0, sumB = 0;
                int count = 0;

                for (int r = startRow; r < startRow + BLOCK_SIZE && r < height; r++) {
                    for (int c = startCol; c < startCol + BLOCK_SIZE && c < width; c++) {
                        sumR += pixels[r][c].getR();
                        sumG += pixels[r][c].getG();
                        sumB += pixels[r][c].getB();
                        count++;
                    }
                }

                RegionData data = new RegionData();
                data.avgR      = (int)(sumR / count);
                data.avgG      = (int)(sumG / count);
                data.avgB      = (int)(sumB / count);
                data.centroidX = startCol + BLOCK_SIZE / 2.0;
                data.centroidY = startRow + BLOCK_SIZE / 2.0;

                verts[br][bc] = graph.insertVertex(data);
            }
        }

        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                Vertex<RegionData, Double> curr = verts[r][c];
                if (c + 1 < cols) {
                    Vertex<RegionData, Double> right = verts[r][c + 1];
                    graph.insertEdge(curr, right,
                            SimilarityDetector.colorDistance(curr.getElement(), right.getElement()));
                }
                if (r + 1 < rows) {
                    Vertex<RegionData, Double> below = verts[r + 1][c];
                    graph.insertEdge(curr, below,
                            SimilarityDetector.colorDistance(curr.getElement(), below.getElement()));
                }
            }
        }
        return graph;
    }

    /**
     * Creates a visualisation image where each cluster is shown in a different random colour.
     * Useful for debugging and presentations.
     * 
     * @param regions     The clusters found in the leaf
     * @param imageWidth  Original image width
     * @param imageHeight Original image height
     * @param blockSize   Size of each block (e.g., 4)
     * @return An image where each cluster has a unique colour
     */
    public BufferedImage createSegmentedImage(
            MyArrayList<MyArrayList<Vertex<RegionData, Double>>> regions,
            int imageWidth, int imageHeight, int blockSize) {

        BufferedImage out = new BufferedImage(imageWidth, imageHeight, BufferedImage.TYPE_INT_RGB);
        java.util.Random rand = new java.util.Random(42);

        for (MyArrayList<Vertex<RegionData, Double>> region : regions) {
            int colour = new java.awt.Color(rand.nextInt(256), rand.nextInt(256), rand.nextInt(256)).getRGB();
            for (Vertex<RegionData, Double> v : region) {
                RegionData d = v.getElement();
                int sx = (int) d.centroidX - blockSize / 2;
                int sy = (int) d.centroidY - blockSize / 2;
                for (int y = sy; y < sy + blockSize; y++)
                    for (int x = sx; x < sx + blockSize; x++)
                        if (x >= 0 && x < imageWidth && y >= 0 && y < imageHeight)
                            out.setRGB(x, y, colour);
            }
        }
        return out;
    }
}