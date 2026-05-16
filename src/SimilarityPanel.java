import Graphs.*;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

/**
 
 * The matrix is computed on a background thread by Main and passed in here
 * pre built so this method never blocks the UI thread.
 */
public class SimilarityPanel {

    private final VBox pane;

    public SimilarityPanel() {
        pane = new VBox(6);
        pane.setPadding(new Insets(8));
    }

    public VBox getPane() { return pane; }

    /**
     * Renders the pre-computed similarity matrix (called on the FX thread).
     */
    public void build(List<String> labels,
                      List<AdjacencyMapGraph<RegionData, Double>> graphs,
                      double[][] sim) {
        pane.getChildren().clear();
        int n = graphs.size();

        if (n < 2) {
            pane.getChildren().add(new Label("Upload at least 2 images first."));
            return;
        }
        Label heading = new Label("Pairwise Vertex to Vertex Comparison");
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 13));

        Label note = new Label(
                 "4×4 block vertices. Average distances are converted to a similarity percentage.");
        note.setFont(Font.font("Arial", 11));
        note.setStyle("-fx-text-fill: #555;");
        note.setWrapText(true);

        pane.getChildren().addAll(heading, note, new Separator());

        GridPane grid = new GridPane();
        grid.setHgap(2);
        grid.setVgap(2);

        grid.add(UIHelper.gridCell("Image", true), 0, 0);
        for (int j = 0; j < n; j++)
            grid.add(UIHelper.gridCell("#" + (j + 1) + " " + UIHelper.shorten(labels.get(j), 10), true),
                    j + 1, 0);

        for (int i = 0; i < n; i++) {
            grid.add(UIHelper.gridCell("#" + (i + 1) + " " + UIHelper.shorten(labels.get(i), 10), true),
                    0, i + 1);
            for (int j = 0; j < n; j++) {
                Label cell = new Label(String.format("%.1f%%", sim[i][j]));
                cell.setFont(Font.font("Arial", 11));
                cell.setMinWidth(72);
                cell.setAlignment(Pos.CENTER);
                cell.setPadding(new Insets(3, 6, 3, 6));
                cell.setStyle("-fx-border-color: #cccccc; -fx-border-width: 1;"
                        + " -fx-background-color: " + UIHelper.simColour(sim[i][j], i == j) + ";");
                grid.add(cell, j + 1, i + 1);
            }
        }

        Label legend = new Label(
                "Legend:  Green = same image (100%)   Yellow ≥ 80%   Blue ≥ 60%   Violet < 60%");
        legend.setFont(Font.font("Arial", 10));
        legend.setStyle("-fx-text-fill: #555;");

        pane.getChildren().addAll(grid, legend);
    }

    public void clear() { pane.getChildren().clear(); }
}