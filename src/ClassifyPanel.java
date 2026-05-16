import Graphs.*;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

/**
 * Classification tab.
 *
 * Rules enforced here:
 * If contamination <= 5% → display as HEALTHY regardless of which
 *    disease was detected (noise level infections don't count).
 * Total contamination percentage is always shown so the user sees the
 *    real measured value even for healthy classified images.
 * The contamination is named after the dominant disease; treatment
 *    recommendations are based on that dominant disease.
 */
public class ClassifyPanel {

    private final VBox pane;

    public ClassifyPanel() {
        pane = new VBox(6);
        pane.setPadding(new Insets(8));
    }

    public VBox getPane() { return pane; }

    public void build(List<String> labels, List<LeafAnalyser.AnalysisReport> reports) {
        pane.getChildren().clear();

        Label heading = new Label("Disease Classification");
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        Label note = new Label(
                "Images with ≤ 5% contamination are classified as Healthy. "
                + "Total contamination is reported under the dominant disease name. "
                + "Treatment is recommended for the dominant disease.");
        note.setFont(Font.font("Arial", 11));
        note.setStyle("-fx-text-fill: #555;");
        note.setWrapText(true);

        pane.getChildren().addAll(heading, note, new Separator());

        for (int i = 0; i < reports.size(); i++) {
            LeafAnalyser.AnalysisReport rpt = reports.get(i);
            if (rpt == null) continue;

            double  pct        = rpt.contaminationPercent;
            boolean isHealthy  = pct <= DiseaseClassifier.HEALTHY_THRESHOLD;

            String displayDisease = isHealthy ? Classifier.HEALTHY : rpt.dominantDisease;
            String displayName    = Classifier.displayName(displayDisease);
            String hex            = Classifier.colourHex(displayDisease);

            String titleText = isHealthy
                    ? String.format("%d.  %s  →  %s   (%.2f%% — below 5%% threshold)",
                            i + 1, UIHelper.shorten(labels.get(i), 22), displayName, pct)
                    : String.format("%d.  %s  →  %s contamination: %.2f%%  (%s)",
                            i + 1, UIHelper.shorten(labels.get(i), 22),
                            displayName, pct, rpt.severityLabel);

            Label titleLbl = new Label(titleText);
            titleLbl.setFont(Font.font("Arial", FontWeight.BOLD, 12));
            titleLbl.setStyle("-fx-text-fill: " + hex + ";");
            titleLbl.setWrapText(true);

            String[] codes = {
                Classifier.HEALTHY, Classifier.NORTHERN_BLIGHT,
                Classifier.COMMON_RUST, Classifier.GRAY_LEAF_SPOT
            };
            StringBuilder sb = new StringBuilder("Colour signatures detected:\n");
            for (int d = 0; d < 4; d++) {
                double[] rgb = rpt.meanRGBByDisease[d];
                if (rgb[0] == 0 && rgb[1] == 0 && rgb[2] == 0) continue;
                int blocks = rpt.blocksByDisease[d];
                sb.append(String.format("  %-24s avg RGB (%.0f, %.0f, %.0f)  blocks: %d%n",
                        Classifier.displayName(codes[d]) + ":",
                        rgb[0], rgb[1], rgb[2], blocks));
            }

            Label colourLbl = new Label(sb.toString().trim());
            colourLbl.setFont(Font.font("Courier New", 11));
            colourLbl.setStyle("-fx-background-color: #f0f0f0; -fx-padding: 5;");
            colourLbl.setWrapText(true);

            StringBuilder recSb = new StringBuilder("Recommendations:\n");
            if (rpt.recommendations != null) {
                for (String r : rpt.recommendations) {
                    recSb.append("  • ").append(r).append("\n");
                }
            }
            Label recLbl = new Label(recSb.toString().trim());
            recLbl.setFont(Font.font("Arial", 11));
            recLbl.setStyle("-fx-background-color: #eaf4fb; -fx-padding: 5;");
            recLbl.setWrapText(true);

            VBox card = new VBox(5, titleLbl, colourLbl, recLbl);
            card.setPadding(new Insets(4, 4, 10, 14));
            pane.getChildren().addAll(card, new Separator());
        }
    }

    public void clear() { pane.getChildren().clear(); }
}