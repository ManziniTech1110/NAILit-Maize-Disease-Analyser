import Graphs.*;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

import java.util.List;

/**
 * Analyser tab : per-image leaf health statistics with:
 * Contamination % and dominant disease (≤5% shown as Healthy)
 * Per-disease confidence intervals (95% CI on R, G, B channels)
 *     computed only on non-background leaf blocks
 * Treatment recommendations from Recommendations.recommend()
 */
public class AnalyserPanel {

    private static final String[] DISEASE_CODES = {
        Classifier.HEALTHY,
        Classifier.NORTHERN_BLIGHT,
        Classifier.COMMON_RUST,
        Classifier.GRAY_LEAF_SPOT
    };

    private final VBox pane;

    public AnalyserPanel() {
        pane = new VBox(6);
        pane.setPadding(new Insets(8));
    }

    public VBox getPane() { return pane; }

    public void build(List<String>                      labels,
                      List<LeafAnalyser.AnalysisReport> reports,
                      List<LeafAnalyser>                analysers) {
        pane.getChildren().clear();

        Label heading = new Label("Leaf Analysis Report");
        heading.setFont(Font.font("Arial", FontWeight.BOLD, 14));

        Label note = new Label(
                "BFS cluster analysis on 4×4 block pixel-region graph. "
                + "Background excluded throughout. "
                + "95% confidence intervals shown per disease class (CI = mean ± 1.96·σ/√n).");
        note.setFont(Font.font("Arial", 11));
        note.setStyle("-fx-text-fill: #555;");
        note.setWrapText(true);

        pane.getChildren().addAll(heading, note, new Separator());

        for (int i = 0; i < reports.size(); i++) {
            LeafAnalyser.AnalysisReport rpt = reports.get(i);
            if (rpt == null) continue;

            double  pct       = rpt.contaminationPercent;
            boolean isHealthy = pct <= DiseaseClassifier.HEALTHY_THRESHOLD;

            String displayDisease = isHealthy ? Classifier.HEALTHY : rpt.dominantDisease;
            String displayName    = Classifier.displayName(displayDisease);
            String hex            = Classifier.colourHex(displayDisease);

            String titleText = isHealthy
                    ? String.format("%d.  %s  →  %s   (%.2f%% — below 5%% threshold)",
                            i + 1, UIHelper.shorten(labels.get(i), 24), displayName, pct)
                    : String.format("%d.  %s  →  %s   (%.2f%% contaminated — %s)",
                            i + 1, UIHelper.shorten(labels.get(i), 24),
                            displayName, pct, rpt.severityLabel);

            Label titleLbl = new Label(titleText);
            titleLbl.setFont(Font.font("Arial", FontWeight.BOLD, 12));
            titleLbl.setStyle("-fx-text-fill: " + hex + ";");
            titleLbl.setWrapText(true);

            Label statsLbl = new Label(String.format(
                    "  Leaf blocks: %d   |   Diseased: %d   |   "
                    + "Overall mean RGB: (%.0f, %.0f, %.0f)   |   Clusters: %s",
                    rpt.totalBlocks, rpt.diseasedBlocks,
                    rpt.meanR, rpt.meanG, rpt.meanB,
                    (i < analysers.size() && analysers.get(i) != null)
                        ? String.valueOf(analysers.get(i).clusterCount()) : "—"));
            statsLbl.setFont(Font.font("Courier New", 11));

            StringBuilder ciSb = new StringBuilder();
            ciSb.append(String.format("  %-22s  %6s  %8s  %8s  %8s  %6s%n",
                    "Disease class", "blocks",
                    "R mean±CI", "G mean±CI", "B mean±CI", ""));
            ciSb.append("  ").append("─".repeat(75)).append("\n");

            for (int d = 0; d < 4; d++) {
                int    n    = rpt.blocksByDisease[d];
                if (n == 0) continue;

                double mR   = rpt.meanRGBByDisease[d][0];
                double mG   = rpt.meanRGBByDisease[d][1];
                double mB   = rpt.meanRGBByDisease[d][2];
                double ciR  = rpt.ciMarginByDisease[d][0];
                double ciG  = rpt.ciMarginByDisease[d][1];
                double ciB  = rpt.ciMarginByDisease[d][2];

                ciSb.append(String.format("  %-22s  %6d  %8s  %8s  %8s%n",
                        Classifier.displayName(DISEASE_CODES[d]),
                        n,
                        fmt(mR, ciR),
                        fmt(mG, ciG),
                        fmt(mB, ciB)));
            }

            Label ciLbl = new Label(ciSb.toString().trim());
            ciLbl.setFont(Font.font("Courier New", 11));
            ciLbl.setStyle("-fx-background-color: #f5f5f5; -fx-padding: 6;");
            ciLbl.setWrapText(false);

            StringBuilder recSb = new StringBuilder("Recommendations:\n");
            if (rpt.recommendations != null) {
                for (String r : rpt.recommendations) {
                    recSb.append("  • ").append(r).append("\n");
                }
            }
            Label recLbl = new Label(recSb.toString().trim());
            recLbl.setFont(Font.font("Arial", 11));
            recLbl.setStyle("-fx-background-color: #eaf4fb; -fx-padding: 6;");
            recLbl.setWrapText(true);

            VBox card = new VBox(5, titleLbl, statsLbl, ciLbl, recLbl);
            card.setPadding(new Insets(4, 4, 10, 14));
            pane.getChildren().addAll(card, new Separator());
        }
    }

    /** Format "mean±CI" compactly */
    private static String fmt(double mean, double ci) {
        return String.format("%.0f±%.1f", mean, ci);
    }

    public void clear() { pane.getChildren().clear(); }
}