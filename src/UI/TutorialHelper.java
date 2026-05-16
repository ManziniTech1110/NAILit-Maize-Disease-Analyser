package UI;

import Graphs.Classifier;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.effect.Glow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import javafx.util.Duration;

/**
 * Anime-style interactive tutorial that SIMULATES using the actual NAILit system
 * Highlights buttons and shows what happens when you click them
 */
public class TutorialHelper {
    
    private static Stage tutorialStage;
    private static int currentStep = 0;
    private static Timeline typewriterTimeline;
    private static Label messageLabel;
    private static VBox mascotBox;
    private static Button uploadBtn, classifyBtn, similarityBtn, analyseBtn, clearBtn;
    @SuppressWarnings("rawtypes")
    private static ComboBox seasonCombo;
    private static TabPane tabs;
    private static boolean isSimulating = false;
    private static String originalSeasonValue;
    
    @SuppressWarnings("rawtypes")
    private static final String[][] TUTORIAL_STEPS = {
        {
            "✨ Welcome to NAILit! ✨",
            "I'm NAILit-chan, your agricultural AI assistant!",
            "Let me SHOW you how to detect maize leaf diseases! 🌽",
            "(I'll actually simulate clicking buttons so you can see what happens!)"
        },
        {
            "📸 STEP 1: Upload Images",
            "First, let's upload some maize leaf photos!",
            "Click the 'Upload Images' button →",
            "I'll simulate it for you to see what happens!",
            "ACTION: uploadBtn"
        },
        {
            "🔬 STEP 2: Disease Classification",
            "Now that we have images, let's CLASSIFY them!",
            "Click the 'Classify Sample' button →",
            "It will analyse each leaf using our GRAPH-based algorithm!",
            "ACTION: classifyBtn"
        },
        {
            "📊 STEP 3: Similarity Matrix",
            "Want to compare multiple leaves?",
            "Click 'Compare Sample' to see the similarity matrix!",
            "This shows you which leaves look alike across your field!",
            "ACTION: similarityBtn"
        },
        {
            "📈 STEP 4: Detailed Analysis",
            "Want the full scientific breakdown?",
            "Click 'Analyze Sample' for detailed statistics!",
            "You'll see contamination % and 95% confidence intervals!",
            "ACTION: analyseBtn"
        },
        {
            "🌱 STEP 5: Seasonal Adjustment",
            "Leaves change colour with seasons!",
            "Use the Season dropdown to match your growing season!",
            "Summer = normal green | Autumn = yellow-green is normal",
            "This prevents false alarms!",
            "ACTION: seasonCombo"
        },
        {
            "🎯 QUICK TIPS",
            "Here's how to get the BEST results:",
            "• Take photos on a plain white/neutral background",
            "• Make sure the leaf fills most of the frame",
            "• Natural daylight works best",
            "• The system automatically ignores soil, sky, and shadows!",
            "ACTION: none"
        },
        {
            "💡 PRO TIP",
            "Early detection saves crops!",
            "If contamination is below 5%, the system says HEALTHY.",
            "This follows agricultural research - minor spots don't need treatment!",
            "But if you see brown spots, act FAST!",
            "ACTION: none"
        },
        {
            "🎉 You're ready! 🎉",
            "Now go diagnose some real maize leaves!",
            "Click 'Clear' to start fresh with your own images.",
            "Remember: Healthy crops = Happy farmers! 🌽💚",
            "ACTION: clearBtn"
        }
    };
    
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void showTutorial(Button upload, Button classify, Button similarity, 
                                    Button analyse, Button clear, ComboBox season,
                                    TabPane tabPane) {
        // Store references to actual UI elements
        uploadBtn = upload;
        classifyBtn = classify;
        similarityBtn = similarity;
        analyseBtn = analyse;
        clearBtn = clear;
        seasonCombo = season;
        tabs = tabPane;
        
        if (tutorialStage != null && tutorialStage.isShowing()) {
            tutorialStage.close();
        }
        
        tutorialStage = new Stage();
        tutorialStage.initModality(Modality.NONE);
        tutorialStage.initStyle(StageStyle.TRANSPARENT);
        tutorialStage.setTitle("NAILit Tutorial - Interactive Demo");
        
        VBox container = new VBox(15);
        container.setStyle(
            "-fx-background-color: linear-gradient(to bottom, #1a3c2a, #0d2618);" +
            "-fx-background-radius: 20;" +
            "-fx-border-radius: 20;" +
            "-fx-border-color: #f9e45b;" +
            "-fx-border-width: 3;"
        );
        container.setPadding(new javafx.geometry.Insets(20));
        container.setMaxWidth(550);
        container.setEffect(new DropShadow(20, Color.BLACK));
        
        // Header
        HBox headerBox = new HBox(10);
        headerBox.setAlignment(Pos.CENTER);
        
        Label titleLabel = new Label("🌸 NAILit Interactive Tutorial 🌸");
        titleLabel.setFont(Font.font("Arial", FontWeight.BOLD, 18));
        titleLabel.setStyle("-fx-text-fill: #f9e45b;");
        
        headerBox.getChildren().add(titleLabel);
        
        // Mascot and message area
        mascotBox = new VBox(10);
        mascotBox.setAlignment(Pos.CENTER);
        mascotBox.setStyle("-fx-background-color: rgba(0,0,0,0.3); -fx-background-radius: 15; -fx-padding: 15;");
        
        // Create anime-style mascot
        VBox mascot = createMascot();
        
        // Message area
        VBox messageBox = new VBox(8);
        messageBox.setAlignment(Pos.CENTER_LEFT);
        
        Label speakerLabel = new Label("🌸 NAILit-chan says:");
        speakerLabel.setFont(Font.font("Arial", FontWeight.BOLD, 12));
        speakerLabel.setStyle("-fx-text-fill: #ffb3d9;");
        
        messageLabel = new Label();
        messageLabel.setFont(Font.font("Comic Sans MS", 12));
        messageLabel.setStyle("-fx-text-fill: #ffffff; -fx-background-color: rgba(0,0,0,0.5); -fx-background-radius: 10; -fx-padding: 10;");
        messageLabel.setWrapText(true);
        messageLabel.setMaxWidth(350);
        
        messageBox.getChildren().addAll(speakerLabel, messageLabel);
        
        HBox mascotMessageBox = new HBox(15);
        mascotMessageBox.setAlignment(Pos.CENTER);
        mascotMessageBox.getChildren().addAll(mascot, messageBox);
        mascotBox.getChildren().add(mascotMessageBox);
        
        // Simulated action indicator
        Label simLabel = new Label("✨ SIMULATING ACTION ✨");
        simLabel.setFont(Font.font("Arial", FontWeight.BOLD, 11));
        simLabel.setStyle("-fx-text-fill: #f9e45b; -fx-background-color: rgba(0,0,0,0.5); -fx-background-radius: 15; -fx-padding: 4 10 4 10;");
        simLabel.setVisible(false);
        mascotBox.getChildren().add(simLabel);
        
        // Progress indicator
        HBox progressBox = new HBox(8);
        progressBox.setAlignment(Pos.CENTER);
        
        Label stepLabel = new Label("Step 1/" + TUTORIAL_STEPS.length);
        stepLabel.setFont(Font.font("Arial", 11));
        stepLabel.setStyle("-fx-text-fill: #a8d5a8;");
        
        ProgressBar progressBar = new ProgressBar(0);
        progressBar.setPrefWidth(250);
        progressBar.setStyle("-fx-accent: #f9e45b;");
        
        progressBox.getChildren().addAll(stepLabel, progressBar);
        
        // Navigation buttons
        HBox navBox = new HBox(12);
        navBox.setAlignment(Pos.CENTER);
        
        Button prevBtn = createTutorialButton("◀ Previous", "#66bb6a");
        Button nextBtn = createTutorialButton("Next ▶", "#f9e45b");
        Button skipBtn = createTutorialButton("Skip", "#ff9800");
        Button resetBtn = createTutorialButton("Start Over", "#2196f3");
        
        prevBtn.setDisable(true);
        
        navBox.getChildren().addAll(prevBtn, nextBtn, skipBtn, resetBtn);
        
        // Close button
        Button closeBtn = new Button("✕");
        closeBtn.setStyle(
            "-fx-background-color: transparent;" +
            "-fx-text-fill: #ff6b6b;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 16px;" +
            "-fx-cursor: hand;"
        );
        closeBtn.setOnMouseEntered(e -> closeBtn.setStyle("-fx-text-fill: #ff4444;"));
        closeBtn.setOnMouseExited(e -> closeBtn.setStyle("-fx-text-fill: #ff6b6b;"));
        
        StackPane headerStack = new StackPane();
        headerStack.getChildren().addAll(headerBox, closeBtn);
        StackPane.setAlignment(closeBtn, Pos.TOP_RIGHT);
        
        container.getChildren().addAll(headerStack, mascotBox, progressBox, navBox);
        
        // Helper function to highlight a button
        java.util.function.Consumer<Button> highlightButton = (btn) -> {
            if (btn != null) {
                String originalStyle = btn.getStyle();
                btn.setStyle(originalStyle + " -fx-effect: dropshadow(gaussian, #f9e45b, 20, 0.5, 0, 0); -fx-scale-x: 1.05; -fx-scale-y: 1.05;");
                Timeline timeline = new Timeline(
                    new KeyFrame(Duration.seconds(1), e -> btn.setStyle(originalStyle + " -fx-scale-x: 1; -fx-scale-y: 1;"))
                );
                timeline.play();
            }
        };
        
        // Helper function to simulate button click
        java.util.function.Consumer<Button> simulateClick = (btn) -> {
            if (btn != null && !isSimulating) {
                isSimulating = true;
                simLabel.setVisible(true);
                simLabel.setText("✨ SIMULATING: " + btn.getText() + " ✨");
                
                // Highlight the button
                String originalStyle = btn.getStyle();
                btn.setStyle(originalStyle + " -fx-effect: dropshadow(gaussian, #f9e45b, 20, 0.5, 0, 0); -fx-scale-x: 1.05; -fx-scale-y: 1.05;");
                
                // Flash effect
                Timeline flash = new Timeline(
                    new KeyFrame(Duration.millis(100), e -> btn.setStyle(originalStyle + " -fx-background-color: #ffffff; -fx-effect: dropshadow(gaussian, #f9e45b, 20, 0.5, 0, 0);")),
                    new KeyFrame(Duration.millis(300), e -> btn.setStyle(originalStyle + " -fx-effect: dropshadow(gaussian, #f9e45b, 20, 0.5, 0, 0); -fx-scale-x: 1.05; -fx-scale-y: 1.05;"))
                );
                flash.play();
                
                // Actually fire the button action after a delay
                Timeline actionDelay = new Timeline(
                    new KeyFrame(Duration.millis(800), e -> {
                        btn.fire();
                        Timeline resetSim = new Timeline(
                            new KeyFrame(Duration.millis(1500), e2 -> {
                                simLabel.setVisible(false);
                                isSimulating = false;
                            })
                        );
                        resetSim.play();
                    })
                );
                actionDelay.play();
                
                // Reset button style after
                Timeline reset = new Timeline(
                    new KeyFrame(Duration.millis(2000), e -> btn.setStyle(originalStyle + " -fx-scale-x: 1; -fx-scale-y: 1;"))
                );
                reset.play();
            }
        };
        
        // Helper for season combo (fixed version)
        Runnable simulateSeasonChange = () -> {
            if (seasonCombo != null && !isSimulating) {
                isSimulating = true;
                simLabel.setVisible(true);
                simLabel.setText("✨ SIMULATING: Season Change ✨");
                
                // Store current value
                originalSeasonValue = (String) seasonCombo.getValue();
                
                String originalStyle = seasonCombo.getStyle();
                seasonCombo.setStyle(originalStyle + " -fx-effect: dropshadow(gaussian, #f9e45b, 20, 0.5, 0, 0);");
                
                Timeline flash = new Timeline(
                    new KeyFrame(Duration.millis(100), e -> seasonCombo.setStyle(originalStyle + " -fx-background-color: #ffffff;")),
                    new KeyFrame(Duration.millis(300), e -> seasonCombo.setStyle(originalStyle + " -fx-effect: dropshadow(gaussian, #f9e45b, 20, 0.5, 0, 0);"))
                );
                flash.play();
                
                Timeline actionDelay = new Timeline(
                    new KeyFrame(Duration.millis(800), e -> {
                        // Change to Autumn
                        seasonCombo.setValue("Autumn (Yellow-Green)");
                        Timeline resetSim = new Timeline(
                            new KeyFrame(Duration.millis(1500), e2 -> {
                                // Change back to original
                                seasonCombo.setValue(originalSeasonValue);
                                simLabel.setVisible(false);
                                isSimulating = false;
                            })
                        );
                        resetSim.play();
                    })
                );
                actionDelay.play();
                
                Timeline reset = new Timeline(
                    new KeyFrame(Duration.millis(2000), e -> seasonCombo.setStyle(originalStyle))
                );
                reset.play();
            }
        };
        
        // Update display function
        Runnable updateDisplay = () -> {
            String[] step = TUTORIAL_STEPS[currentStep];
            StringBuilder text = new StringBuilder();
            String action = null;
            
            for (String line : step) {
                if (line.startsWith("ACTION:")) {
                    action = line.substring(7).trim();
                } else {
                    text.append(line).append("\n");
                }
            }
            animateTypewriter(text.toString());
            
            stepLabel.setText("Step " + (currentStep + 1) + "/" + TUTORIAL_STEPS.length);
            progressBar.setProgress((currentStep + 1.0) / TUTORIAL_STEPS.length);
            
            prevBtn.setDisable(currentStep == 0);
            nextBtn.setText(currentStep == TUTORIAL_STEPS.length - 1 ? "Finish ✨" : "Next ▶");
            
            // Perform the action for this step
            if (action != null && !action.equals("none")) {
                switch (action) {
                    case "uploadBtn":
                        highlightButton.accept(uploadBtn);
                        simulateClick.accept(uploadBtn);
                        break;
                    case "classifyBtn":
                        highlightButton.accept(classifyBtn);
                        simulateClick.accept(classifyBtn);
                        break;
                    case "similarityBtn":
                        highlightButton.accept(similarityBtn);
                        simulateClick.accept(similarityBtn);
                        break;
                    case "analyseBtn":
                        highlightButton.accept(analyseBtn);
                        simulateClick.accept(analyseBtn);
                        break;
                    case "clearBtn":
                        highlightButton.accept(clearBtn);
                        simulateClick.accept(clearBtn);
                        break;
                    case "seasonCombo":
                        simulateSeasonChange.run();
                        break;
                }
            }
            
            // Animate mascot
            animateMascot();
        };
        
        // Button actions
        nextBtn.setOnAction(e -> {
            if (currentStep < TUTORIAL_STEPS.length - 1) {
                currentStep++;
                updateDisplay.run();
            } else {
                tutorialStage.close();
            }
        });
        
        prevBtn.setOnAction(e -> {
            if (currentStep > 0) {
                currentStep--;
                updateDisplay.run();
            }
        });
        
        skipBtn.setOnAction(e -> {
            isSimulating = false;
            tutorialStage.close();
        });
        
        resetBtn.setOnAction(e -> {
            currentStep = 0;
            updateDisplay.run();
        });
        
        closeBtn.setOnAction(e -> {
            isSimulating = false;
            tutorialStage.close();
        });
        
        // Initial display
        updateDisplay.run();
        
        Scene scene = new Scene(container);
        scene.setFill(Color.TRANSPARENT);
        tutorialStage.setScene(scene);
        tutorialStage.show();
    }
    
    private static VBox createMascot() {
        VBox character = new VBox(2);
        character.setAlignment(Pos.CENTER);
        character.setPrefWidth(100);
        character.setPrefHeight(100);
        
        // Face circle
        Circle face = new Circle(35);
        face.setFill(Color.rgb(255, 230, 200));
        face.setStroke(Color.rgb(200, 150, 100));
        face.setStrokeWidth(2);
        
        // Eyes
        Circle leftEye = new Circle(12, 22, 5);
        leftEye.setFill(Color.BLACK);
        Circle rightEye = new Circle(58, 22, 5);
        rightEye.setFill(Color.BLACK);
        
        // Eye highlights
        Circle leftSparkle = new Circle(10, 19, 2);
        leftSparkle.setFill(Color.WHITE);
        Circle rightSparkle = new Circle(56, 19, 2);
        rightSparkle.setFill(Color.WHITE);
        
        // Happy mouth
        javafx.scene.shape.Arc mouth = new javafx.scene.shape.Arc();
        mouth.setCenterX(35);
        mouth.setCenterY(45);
        mouth.setRadiusX(15);
        mouth.setRadiusY(10);
        mouth.setStartAngle(180);
        mouth.setLength(180);
        mouth.setType(javafx.scene.shape.ArcType.OPEN);
        mouth.setStroke(Color.rgb(150, 80, 50));
        mouth.setStrokeWidth(2.5);
        mouth.setFill(null);
        
        // Blush
        Circle leftBlush = new Circle(12, 42, 8);
        leftBlush.setFill(Color.rgb(255, 150, 150, 0.5));
        Circle rightBlush = new Circle(58, 42, 8);
        rightBlush.setFill(Color.rgb(255, 150, 150, 0.5));
        
        // Corn crown
        VBox cornCrown = new VBox(1);
        cornCrown.setAlignment(Pos.CENTER);
        Rectangle kernel1 = new Rectangle(20, 5, 8, 10);
        kernel1.setFill(Color.rgb(249, 228, 91));
        Rectangle kernel2 = new Rectangle(35, 3, 8, 12);
        kernel2.setFill(Color.rgb(249, 228, 91));
        Rectangle kernel3 = new Rectangle(50, 5, 8, 10);
        kernel3.setFill(Color.rgb(249, 228, 91));
        cornCrown.getChildren().addAll(kernel1, kernel2, kernel3);
        cornCrown.setTranslateY(-25);
        
        character.getChildren().addAll(face, leftEye, rightEye, leftSparkle, rightSparkle, 
                                        mouth, leftBlush, rightBlush, cornCrown);
        
        VBox wrapper = new VBox(character);
        wrapper.setAlignment(Pos.CENTER);
        return wrapper;
    }
    
    private static void animateTypewriter(String text) {
        if (typewriterTimeline != null) {
            typewriterTimeline.stop();
        }
        
        messageLabel.setText("");
        final int[] index = {0};
        final String[] chars = text.split("");
        
        typewriterTimeline = new Timeline();
        typewriterTimeline.setCycleCount(chars.length);
        
        KeyFrame keyFrame = new KeyFrame(Duration.millis(25), e -> {
            if (index[0] < chars.length) {
                messageLabel.setText(messageLabel.getText() + chars[index[0]]);
                index[0]++;
            }
        });
        
        typewriterTimeline.getKeyFrames().add(keyFrame);
        typewriterTimeline.play();
    }
    
    private static void animateMascot() {
        if (mascotBox != null) {
            Glow glow = new Glow(0.5);
            mascotBox.setEffect(glow);
            Timeline timeline = new Timeline(
                new KeyFrame(Duration.seconds(0.3), e -> mascotBox.setEffect(null))
            );
            timeline.play();
        }
    }
    
    private static Button createTutorialButton(String text, String color) {
        Button btn = new Button(text);
        btn.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 12px;" +
            "-fx-padding: 8 15 8 15;" +
            "-fx-background-radius: 20;" +
            "-fx-cursor: hand;"
        );
        btn.setOnMouseEntered(e -> btn.setStyle(
            "-fx-background-color: " + darkenColor(color) + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 12px;" +
            "-fx-padding: 8 15 8 15;" +
            "-fx-background-radius: 20;" +
            "-fx-cursor: hand;"
        ));
        btn.setOnMouseExited(e -> btn.setStyle(
            "-fx-background-color: " + color + ";" +
            "-fx-text-fill: white;" +
            "-fx-font-weight: bold;" +
            "-fx-font-size: 12px;" +
            "-fx-padding: 8 15 8 15;" +
            "-fx-background-radius: 20;" +
            "-fx-cursor: hand;"
        ));
        return btn;
    }
    
    private static String darkenColor(String color) {
        switch(color) {
            case "#66bb6a": return "#388e3c";
            case "#f9e45b": return "#d4a017";
            case "#ff9800": return "#e65100";
            case "#2196f3": return "#1565c0";
            default: return "#333333";
        }
    }
}