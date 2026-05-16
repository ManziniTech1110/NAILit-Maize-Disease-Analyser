import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

/**
 * UI HELPER FUNCTIONS
 * 
 * This class provides small helper functions used across multiple UI panels.
 * It prevents code duplication and keeps the UI consistent.
 * 
 * Functions include:
 *  Creating styled grid cells for the similarity matrix
 *  Choosing colours for similarity cells based on percentage
 *  Shortening long file names with ellipsis
 *  Converting disease severity percentage to a colour
 */
public class UIHelper {

    /**
     * Creates a single cell for the similarity matrix grid.
     * 
     * @param text   The text to display (e.g., "Image 1", "87.5%")
     * @param header If true, the cell is styled as a header (bold, grey background)
     * @return A styled Label that can be placed in a GridPane
     */
    public static Label gridCell(String text, boolean header) {
        Label lbl = new Label(text);
        lbl.setFont(Font.font("Arial", header ? FontWeight.BOLD : FontWeight.NORMAL, 11));
        lbl.setPadding(new Insets(3, 6, 3, 6));
        lbl.setMinWidth(72);
        lbl.setAlignment(Pos.CENTER);
        lbl.setStyle("-fx-border-color: #aaaaaa; -fx-border-width: 1;"
                + (header ? " -fx-background-color: #dddddd;" : ""));
        return lbl;
    }

    /**
     * Chooses a background colour for a similarity matrix cell based on the percentage.
     * 
     * @param pct  Similarity percentage (0 to 100)
     * @param self True if this cell compares an image to itself (always 100%)
     * @return A hex colour code (e.g., "#c8e6c9" for green)
     */
    public static String simColour(double pct, boolean self) {
        if (self)      return "#c8e6c9";
        if (pct >= 80) return "#fff9c4";
        if (pct >= 60) return "#bbdefb";
        return                "#FECBA6";
    }

    /**
     * Shortens a long string by cutting it and adding "..."
     * 
     * @param s   The original string (e.g., "very_long_image_name.jpg")
     * @param max Maximum length allowed (e.g., 16)
     * @return The shortened string (e.g., "very_long_imag…")
     */
    public static String shorten(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 1) + "…";
    }

    /**
     * Converts a disease severity percentage to a colour.
     * More severe = darker / more red.
     * 
     * @param pct Contamination percentage (0 to 100)
     * @return A hex colour code representing the severity level
     */
    public static String severityHex(double pct) {
        if (pct <=5  )  return "#27ae60";
        if (pct < 20) return "#d4ac0d";
        if (pct < 40) return "#ca6f1e";
        if (pct < 65) return "#cb4335";
        return              "#7b241c";
    }
}