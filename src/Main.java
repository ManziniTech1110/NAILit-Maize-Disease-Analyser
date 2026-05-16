import javafx.application.Application;
import javafx.geometry.Orientation;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import Graphs.*;
import UI.TutorialHelper;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class Main extends Application {

    private final List<File>                                  files     = new ArrayList<>();
    private final List<String>                                labels    = new ArrayList<>();
    private final List<LeafAnalyser.AnalysisReport>           reports   = new ArrayList<>();
    private final List<AdjacencyMapGraph<RegionData, Double>> graphs    = new ArrayList<>();
    private final List<LeafAnalyser>                          analysers = new ArrayList<>();

    private HBox   previewRow;
    private Label  statusLabel;
    private Button classifyBtn, similarityBtn, analyseBtn, uploadBtn, clearBtn, tutorialBtn;
    private ComboBox<String> seasonCombo;
    private TabPane tabs;

    private ClassifyPanel    classifyPanel;
    private SimilarityPanel  similarityPanel;
    private AnalyserPanel    analyserPanel;

    @Override
    public void start(Stage stage) {
        classifyPanel   = new ClassifyPanel();
        similarityPanel = new SimilarityPanel();
        analyserPanel   = new AnalyserPanel();

        VBox titleBox = new VBox(5);
        titleBox.setAlignment(Pos.CENTER);
        
        Label teamLabel = new Label(" NAILit");
        teamLabel.setFont(Font.font("Arial", FontWeight.BOLD, 28));
        teamLabel.setStyle("-fx-text-fill: #f9e45b;");
        
        Label title = new Label("Maize Leaf Disease Analyser");
        title.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        title.setStyle("-fx-text-fill: #e8f5e8;");
        
        titleBox.getChildren().addAll(teamLabel, title);

        HBox toolbar = new HBox(10);
        toolbar.setAlignment(Pos.CENTER_LEFT);
        toolbar.setPadding(new Insets(10));
        toolbar.setStyle("-fx-background-color: rgba(0,0,0,0.3); -fx-background-radius: 10;");

        uploadBtn = createButton("Upload Images", "#66bb6a");
        classifyBtn = createButton("Classify Sample", "#7be37f");
        similarityBtn = createButton("Compare Sample", "#66bb6a");
        analyseBtn = createButton("Analyze Sample", "#7be37f");
        clearBtn = createButton("Clear", "#fbc02d");
        Button btnExit = createButton("Exit", "#c62828");
        tutorialBtn = createButton("🎮 Tutorial", "#9c27b0");
        
        Label seasonLabel = new Label("Season:");
        seasonLabel.setStyle("-fx-text-fill: white; -fx-font-weight: bold;");
        seasonCombo = new ComboBox<>();
        seasonCombo.getItems().addAll("Summer (Green)", "Autumn (Yellow-Green)", "Spring (Light Green)", "Winter (Dormant)");
        seasonCombo.setValue("Summer (Green)");
        seasonCombo.setStyle("-fx-background-color: #f0f0f0; -fx-font-weight: bold;");
        
        seasonCombo.setOnAction(e -> {
            String selected = seasonCombo.getValue();
            if (selected.contains("Autumn")) {
                Classifier.setSeason(Classifier.SEASON_AUTUMN);
            } else if (selected.contains("Winter")) {
                Classifier.setSeason(Classifier.SEASON_WINTER);
            } else if (selected.contains("Spring")) {
                Classifier.setSeason(Classifier.SEASON_SPRING);
            } else {
                Classifier.setSeason(Classifier.SEASON_SUMMER);
            }
            statusLabel.setText("Season set to: " + selected);
        });

        classifyBtn.setDisable(true);
        similarityBtn.setDisable(true);
        analyseBtn.setDisable(true);

        uploadBtn.setOnAction(e  -> handleUpload(stage));
        classifyBtn.setOnAction(e -> runClassify());
        similarityBtn.setOnAction(e -> runSimilarity());
        analyseBtn.setOnAction(e  -> runAnalyse());
        clearBtn.setOnAction(e   -> clearAll());
        btnExit.setOnAction(e -> stage.close());
        
        // Tutorial button - passes actual UI references
        tutorialBtn.setOnAction(e -> TutorialHelper.showTutorial(
            uploadBtn, classifyBtn, similarityBtn, analyseBtn, clearBtn, seasonCombo, tabs
        ));
        
        statusLabel = new Label(" Ready. Upload maize leaf images.");
        statusLabel.setStyle("-fx-text-fill: #d4d4d4; -fx-padding: 5;");
        
        toolbar.getChildren().addAll(uploadBtn, classifyBtn, similarityBtn, analyseBtn, clearBtn, btnExit, tutorialBtn,
                                     new Separator(Orientation.VERTICAL), seasonLabel, seasonCombo, statusLabel);

        previewRow = new HBox(8);
        previewRow.setPadding(new Insets(10));
        previewRow.setMinHeight(160);
        previewRow.setStyle("-fx-background-color: rgba(0,0,0,0.2); -fx-background-radius: 10;");

        ScrollPane previewScroll = new ScrollPane(previewRow);
        previewScroll.setFitToHeight(false);
        previewScroll.setMinHeight(175);
        previewScroll.setPrefHeight(175);
        previewScroll.setMaxHeight(175);
        previewScroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        previewScroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        previewScroll.setStyle("-fx-background: transparent; -fx-background-color: transparent;");

        // Create three tabs
        Tab classifyTab   = new Tab(" Classify",   new ScrollPane(classifyPanel.getPane()));
        Tab similarityTab = new Tab(" Similarity", new ScrollPane(similarityPanel.getPane()));
        Tab analyserTab   = new Tab(" Analyser",   new ScrollPane(analyserPanel.getPane()));

        classifyTab.setClosable(false);
        similarityTab.setClosable(false);
        analyserTab.setClosable(false);

        tabs = new TabPane(classifyTab, similarityTab, analyserTab);
        tabs.setStyle("-fx-background-color: #2d2d2d; -fx-tab-text-fill: white;");
        VBox.setVgrow(tabs, Priority.ALWAYS);

        VBox root = new VBox(8);
        root.setStyle("-fx-background-color: linear-gradient(to bottom, #307330, #0d260d);");
        root.setPadding(new Insets(15));
        Label lblUpload = new Label("  Uploaded Images:");
        lblUpload.setStyle("-fx-text-fill: white");
        root.getChildren().addAll(titleBox, toolbar, 
                                  lblUpload, previewScroll,
                                  new Separator(), tabs);

        stage.setTitle("NAILit — Maize Leaf Disease Analyser");
        stage.setScene(new Scene(root, 1250, 650));
        stage.show();
    }

    private void handleUpload(Stage stage) {
        FileChooser fc = new FileChooser();
        fc.setTitle("Select Maize Leaf Images");
        fc.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Images", "*.jpg", "*.jpeg", "*.png"));

        List<File> chosen = fc.showOpenMultipleDialog(stage);
        if (chosen == null) return;

        List<File> newFiles = new ArrayList<>();
        for (File f : chosen) {
            if (files.contains(f)) continue;
            files.add(f);
            labels.add(f.getName());
            newFiles.add(f);

            ImageView iv = new ImageView(new Image(f.toURI().toString(), 120, 110, true, true));
            iv.setFitWidth(120);
            iv.setFitHeight(110);
            iv.setPreserveRatio(true);

            Label nameLbl   = new Label(UIHelper.shorten(f.getName(), 16));
            nameLbl.setStyle("-fx-text-fill: white;");
            nameLbl.setFont(Font.font("Arial", 10));

            Label statusLbl = new Label("Analysing...");
            statusLbl.setFont(Font.font("Arial", 10));
            statusLbl.setStyle("-fx-text-fill: #f39c12");

            VBox card = new VBox(3, iv, nameLbl, statusLbl);
            card.setAlignment(Pos.CENTER);
            card.setPadding(new Insets(8));
            card.setMinWidth(130);
            card.setMaxWidth(130);
            card.setStyle("-fx-border-color: #f9e45b; -fx-border-width: 1; -fx-background-color: rgba(0,0,0,0.4); -fx-border-radius: 8; -fx-background-radius: 8;");
            card.setUserData(statusLbl);
            previewRow.getChildren().add(card);
        }

        if (!newFiles.isEmpty()) {
            statusLabel.setText(" Analysing " + newFiles.size() + " image(s)...");
            classifyBtn.setDisable(true);
            similarityBtn.setDisable(true);
            analyseBtn.setDisable(true);
            runAnalysisBackground(newFiles);
        }
    }

    private void runAnalysisBackground(List<File> newFiles) {
        int offset = files.size() - newFiles.size();

        Task<Void> task = new Task<>() {
            @Override
            protected Void call() {
                for (int i = 0; i < newFiles.size(); i++) {
                    File f = newFiles.get(i);
                    AdjacencyMapGraph<RegionData, Double> graph = ImageLoader.load(f);

                    LeafAnalyser analyser = null;
                    LeafAnalyser.AnalysisReport analysisReport = null;
                    if (graph != null) {
                        analyser = new LeafAnalyser(graph, Config.CLUSTER_THRESHOLD);
                        analysisReport = analyser.buildReport();
                    }

                    final int cardIdx      = offset + i;
                    final LeafAnalyser fa  = analyser;
                    final LeafAnalyser.AnalysisReport fr = analysisReport;
                    final AdjacencyMapGraph<RegionData, Double> fg = graph;

                    Platform.runLater(() -> {
                        reports.add(fr);
                        graphs.add(fg);
                        analysers.add(fa);
                        updateCard(cardIdx, fr);
                    });
                }
                Platform.runLater(() -> {
                    boolean any  = !reports.isEmpty();
                    boolean two  = graphs.size() >= 2;
                    classifyBtn.setDisable(!any);
                    similarityBtn.setDisable(!two);
                    analyseBtn.setDisable(!any);
                    statusLabel.setText(" " + files.size() + " image(s) ready.");
                });
                return null;
            }
        };
        new Thread(task, "analysis-thread").start();
    }

    private void updateCard(int idx, LeafAnalyser.AnalysisReport rpt) {
        if (idx >= previewRow.getChildren().size()) return;
        VBox  card = (VBox) previewRow.getChildren().get(idx);
        Label lbl  = (Label) card.getUserData();
        if (rpt == null) {
            lbl.setText(" Load error");
            lbl.setStyle("-fx-text-fill: red;");
        } else {
            lbl.setText(String.format("%s",
                    UIHelper.shorten(Classifier.displayName(rpt.dominantDisease), 12)));
            lbl.setStyle("-fx-text-fill: " + UIHelper.severityHex(rpt.contaminationPercent) + "; -fx-font-weight: bold;");
        }
    }

    private void runClassify() {
        if (reports.isEmpty()) { statusLabel.setText(" Upload images first."); return; }
        classifyPanel.build(labels, reports);
        statusLabel.setText(" Classification complete.");
    }

    private void runSimilarity() {
        if (graphs.size() < 2) { statusLabel.setText(" Need at least 2 images."); return; }
        statusLabel.setText(" Computing similarity...");
        similarityBtn.setDisable(true);

        List<String>                                labels2 = new ArrayList<>(labels);
        List<AdjacencyMapGraph<RegionData, Double>> graphs2 = new ArrayList<>(graphs);

        Task<double[][]> task = new Task<>() {
            @Override
            protected double[][] call() {
                int n = graphs2.size();
                double[][] sim = new double[n][n];
                for (int i = 0; i < n; i++) {
                    for (int j = 0; j < n; j++) {
                        if (i == j) { sim[i][j] = 100.0; continue; }
                        if (graphs2.get(i) == null || graphs2.get(j) == null) continue;
                        if (j > i) sim[i][j] = SimilarityDetector.compare(graphs2.get(i), graphs2.get(j));
                        else        sim[i][j] = sim[j][i];
                    }
                }
                return sim;
            }
        };
        task.setOnSucceeded(e -> {
            similarityPanel.build(labels2, graphs2, task.getValue());
            similarityBtn.setDisable(false);
            statusLabel.setText(" Similarity done.");
        });
        task.setOnFailed(e -> {
            similarityBtn.setDisable(false);
            statusLabel.setText(" Similarity failed.");
        });
        new Thread(task, "similarity-thread").start();
    }

    private void runAnalyse() {
        if (reports.isEmpty()) { statusLabel.setText(" Upload images first."); return; }
        analyserPanel.build(labels, reports, analysers);
        statusLabel.setText(" Analysis complete.");
    }

    private void clearAll() {
        files.clear(); labels.clear(); reports.clear(); graphs.clear(); analysers.clear();
        previewRow.getChildren().clear();
        classifyPanel.clear();
        similarityPanel.clear();
        analyserPanel.clear();
        statusLabel.setText(" Ready. Upload maize leaf images.");
        classifyBtn.setDisable(true);
        similarityBtn.setDisable(true);
        analyseBtn.setDisable(true);
    }
    
    private Button createButton(String txt, String color){
        Button btn = new Button(txt);
        btn.setMaxWidth(Double.MAX_VALUE);
        btn.setStyle("-fx-background-color: "+color+";"+"-fx-text-fill: white;"+"-fx-font-weight: bold;"+"-fx-padding: 10px;"+"-fx-background-radius:5;");
        btn.setOnMouseEntered(e -> btn.setStyle("-fx-background-color: " + darkenColor(color) + ";-fx-text-fill: white;-fx-font-weight: bold;-fx-padding: 10;-fx-cursor: hand;-fx-background-radius: 5;"));
        btn.setOnMouseExited(e -> btn.setStyle("-fx-background-color: " + color + ";-fx-text-fill: white;-fx-font-weight: bold;-fx-padding: 10;-fx-cursor: hand;-fx-background-radius: 5;"));
        return btn;
    }
    
    private String darkenColor(String color) {
        switch(color) {
            case "#66bb6a": return "#388e3c";
            case "#7be37f": return "#1b5e20";
            case "#81c784": return "#4caf50";
            case "#fbc02d": return "#f9a825";
            case "#c62828": return "#8e0000";
            default: return color;
        }
    }

    public static void main(String[] args) { 
        launch(args); 
    }
}