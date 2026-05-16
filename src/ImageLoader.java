import Graphs.*;
import Graphs.*;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Handles reading an image file and converting it to the pixel-region graph.
 */
public class ImageLoader {

    /**
     * reads the file, builds PixelNode array, returns the graph.
     * returns null if the file can't be read.
     */
    public static AdjacencyMapGraph<RegionData, Double> load(File f) {
        try {
            BufferedImage img = ImageIO.read(f);
            if (img == null) return null;

            int w = img.getWidth(), h = img.getHeight();
            PixelNode[][] pixels = new PixelNode[h][w];

            for (int row = 0; row < h; row++) {
                for (int col = 0; col < w; col++) {
                    int rgb = img.getRGB(col, row);
                    pixels[row][col] = new PixelNode(
                            (rgb >> 16) & 0xff,
                            (rgb >> 8)  & 0xff,
                             rgb        & 0xff,
                             col, row);
                }
            }

            return new ImageSegmenter().buildGraph(pixels);
        } catch (Exception e) {
            System.err.println("Could not load image: " + f.getName() + " — " + e.getMessage());
            return null;
        }
    }
}