package se233.audioconverter.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.input.Dragboard;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.*;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import se233.audioconverter.controller.ConversionController;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MainView extends BorderPane {
    private final ConversionController controller;
    private final TextArea logArea;
    private final Button convertBtn;
    private final ComboBox<String> formatBox;
    private final Slider qualitySlider;
    private final Label qualityLabel;
    private final ComboBox<Integer> sampleRateBox;
    private final ComboBox<String> channelsBox;
    private final RadioButton constantBitrateBtn, variableBitrateBtn;
    private final List<File> selectedFiles = new ArrayList<>();
    private final VBox dropZone;
    private final ListView<String> fileListView;

    private File outputDirectory = null;

    public MainView() {
        controller = new ConversionController(this);
        setPadding(new Insets(15));

        // Title
        Label title = new Label("🎵 Audio Converter");
        title.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        HBox topBar = new HBox(title);
        topBar.setPadding(new Insets(0, 0, 15, 0));
        topBar.setAlignment(Pos.CENTER);

        // === 1. DROP ZONE ===
        dropZone = new VBox(10);
        dropZone.setAlignment(Pos.CENTER);
        dropZone.setStyle("-fx-border-color: #999; -fx-border-width: 2; -fx-border-style: dashed; " +
                "-fx-background-color: #f5f5f5; -fx-padding: 30;");
        dropZone.setPrefHeight(150);

        Label dropLabel = new Label("📁 Drag file(s) here");
        dropLabel.setStyle("-fx-font-size: 16px; -fx-text-fill: #666;");
        Label dropSubLabel = new Label("Supported: mp3, wav, m4a, flac");
        dropSubLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #999;");

        Button browseBtn = new Button("or Browse Files");
        browseBtn.setOnAction(e -> chooseFiles());

        dropZone.getChildren().addAll(dropLabel, dropSubLabel, browseBtn);

        // Drag and Drop handlers
        setupDragAndDrop();

        // File list display
        fileListView = new ListView<>();
        fileListView.setPrefHeight(100);
        fileListView.setPlaceholder(new Label("No files selected"));

        VBox dropSection = new VBox(10, dropZone, fileListView);

        // === 2. CONFIGURATION ===
        VBox configSection = new VBox(15);
        configSection.setStyle("-fx-background-color: #fafafa; -fx-padding: 15; -fx-border-color: #ddd; -fx-border-width: 1;");

        Label configTitle = new Label("⚙️ Configuration");
        configTitle.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        // Output Format
        HBox formatRow = new HBox(10);
        formatRow.setAlignment(Pos.CENTER_LEFT);
        Label formatLabel = new Label("Output format:");
        formatLabel.setPrefWidth(120);
        formatBox = new ComboBox<>();
        formatBox.getItems().addAll("mp3", "wav", "m4a", "flac");
        formatBox.setValue("mp3");
        formatBox.setOnAction(e -> updateQualityOptions());
        formatRow.getChildren().addAll(formatLabel, formatBox);

        // Quality slider
        VBox qualitySection = new VBox(8);
        HBox qualityHeader = new HBox(10);
        qualityHeader.setAlignment(Pos.CENTER_LEFT);
        Label qualLabel = new Label("Quality:");
        qualLabel.setPrefWidth(120);
        qualityLabel = new Label("Standard (128 kbps)");
        qualityHeader.getChildren().addAll(qualLabel, qualityLabel);

        qualitySlider = new Slider(0, 3, 1);
        qualitySlider.setShowTickMarks(true);
        qualitySlider.setShowTickLabels(false);
        qualitySlider.setMajorTickUnit(1);
        qualitySlider.setMinorTickCount(0);
        qualitySlider.setSnapToTicks(true);
        qualitySlider.setPrefWidth(400);

        HBox sliderLabels = new HBox();
        sliderLabels.setAlignment(Pos.CENTER);
        sliderLabels.setSpacing(90);
        Label ecoLabel = new Label("Economy\n64 kbps");
        ecoLabel.setStyle("-fx-font-size: 10px; -fx-text-alignment: center;");
        Label stdLabel = new Label("Standard\n128 kbps");
        stdLabel.setStyle("-fx-font-size: 10px; -fx-text-alignment: center;");
        Label goodLabel = new Label("Good\n192 kbps");
        goodLabel.setStyle("-fx-font-size: 10px; -fx-text-alignment: center;");
        Label bestLabel = new Label("Best\n320 kbps");
        bestLabel.setStyle("-fx-font-size: 10px; -fx-text-alignment: center;");
        sliderLabels.getChildren().addAll(ecoLabel, stdLabel, goodLabel, bestLabel);

        qualitySlider.valueProperty().addListener((obs, old, val) -> {
            updateQualityLabel(val.intValue());
        });

        qualitySection.getChildren().addAll(qualityHeader, qualitySlider, sliderLabels);

        // Advanced Settings button and panel
        Button advancedBtn = new Button("Advanced settings");
        advancedBtn.setStyle("-fx-background-color: #e0e0e0;");

        VBox advancedPanel = new VBox(10);
        advancedPanel.setStyle("-fx-padding: 10; -fx-background-color: #f0f0f0; -fx-border-color: #ccc; -fx-border-width: 1;");
        advancedPanel.setVisible(false);
        advancedPanel.setManaged(false);

        // Bitrate mode
        HBox bitrateRow = new HBox(15);
        bitrateRow.setAlignment(Pos.CENTER_LEFT);
        Label bitrateLabel = new Label("Bitrate:");
        bitrateLabel.setPrefWidth(100);
        constantBitrateBtn = new RadioButton("Constant");
        constantBitrateBtn.setSelected(true);
        variableBitrateBtn = new RadioButton("Variable");
        ToggleGroup bitrateGroup = new ToggleGroup();
        constantBitrateBtn.setToggleGroup(bitrateGroup);
        variableBitrateBtn.setToggleGroup(bitrateGroup);
        bitrateRow.getChildren().addAll(bitrateLabel, constantBitrateBtn, variableBitrateBtn);

        // Sample Rate
        HBox sampleRateRow = new HBox(10);
        sampleRateRow.setAlignment(Pos.CENTER_LEFT);
        Label sampleLabel = new Label("Sample rate:");
        sampleLabel.setPrefWidth(100);
        sampleRateBox = new ComboBox<>();
        sampleRateBox.getItems().addAll(8000, 11025, 16000, 22050, 44100, 48000, 96000);
        sampleRateBox.setValue(44100);
        Label hzLabel = new Label("Hz");
        sampleRateRow.getChildren().addAll(sampleLabel, sampleRateBox, hzLabel);

        // Channels
        HBox channelsRow = new HBox(10);
        channelsRow.setAlignment(Pos.CENTER_LEFT);
        Label channelsLabel = new Label("Channels:");
        channelsLabel.setPrefWidth(100);
        channelsBox = new ComboBox<>();
        channelsBox.getItems().addAll("Mono", "Stereo");
        channelsBox.setValue("Stereo");
        channelsRow.getChildren().addAll(channelsLabel, channelsBox);

        advancedPanel.getChildren().addAll(
                new Label("Advanced Settings:"),
                bitrateRow,
                sampleRateRow,
                channelsRow
        );

        advancedBtn.setOnAction(e -> {
            advancedPanel.setVisible(!advancedPanel.isVisible());
            advancedPanel.setManaged(!advancedPanel.isManaged());
            advancedBtn.setText(advancedPanel.isVisible() ? "Hide advanced settings" : "Advanced settings");
        });

        configSection.getChildren().addAll(
                configTitle,
                formatRow,
                qualitySection,
                advancedBtn,
                advancedPanel
        );

        // === 3. PROCESSING ===
        HBox processingRow = new HBox(15);
        processingRow.setAlignment(Pos.CENTER);
        processingRow.setPadding(new Insets(15, 0, 0, 0));

        Button selectOutputBtn = new Button("Select Output Folder");
        selectOutputBtn.setOnAction(e -> chooseOutputDirectory());

        convertBtn = new Button("🎵 Convert");
        convertBtn.setStyle("-fx-background-color: #4CAF50; -fx-text-fill: white; -fx-font-size: 14px; -fx-font-weight: bold;");
        convertBtn.setPrefWidth(150);
        convertBtn.setOnAction(e -> convertFiles());

        processingRow.getChildren().addAll(selectOutputBtn, convertBtn);

        // Log output
        logArea = new TextArea();
        logArea.setEditable(false);
        logArea.setPrefHeight(150);
        logArea.setWrapText(true);
        logArea.setStyle("-fx-font-family: monospace; -fx-font-size: 11px;");

        VBox logSection = new VBox(5);
        Label logTitle = new Label("📋 Conversion Log:");
        logTitle.setStyle("-fx-font-weight: bold;");
        logSection.getChildren().addAll(logTitle, logArea);

        // Main layout
        VBox mainContent = new VBox(20);
        mainContent.getChildren().addAll(
                topBar,
                dropSection,
                configSection,
                processingRow,
                logSection
        );

        setCenter(mainContent);

        // Initial log message
        appendLog("👋 Welcome! Drop audio files or click Browse to get started.\n");
    }

    private void setupDragAndDrop() {
        dropZone.setOnDragOver(event -> {
            if (event.getGestureSource() != dropZone && event.getDragboard().hasFiles()) {
                event.acceptTransferModes(TransferMode.COPY);
                dropZone.setStyle("-fx-border-color: #4CAF50; -fx-border-width: 3; -fx-border-style: dashed; " +
                        "-fx-background-color: #e8f5e9; -fx-padding: 30;");
            }
            event.consume();
        });

        dropZone.setOnDragExited(event -> {
            dropZone.setStyle("-fx-border-color: #999; -fx-border-width: 2; -fx-border-style: dashed; " +
                    "-fx-background-color: #f5f5f5; -fx-padding: 30;");
            event.consume();
        });

        dropZone.setOnDragDropped(event -> {
            Dragboard db = event.getDragboard();
            boolean success = false;
            if (db.hasFiles()) {
                List<File> files = db.getFiles();
                List<File> validFiles = new ArrayList<>();

                for (File file : files) {
                    String name = file.getName().toLowerCase();
                    if (name.endsWith(".mp3") || name.endsWith(".wav") ||
                            name.endsWith(".m4a") || name.endsWith(".flac") ||
                            name.endsWith(".ogg") || name.endsWith(".aac")) {
                        validFiles.add(file);
                    }
                }

                if (!validFiles.isEmpty()) {
                    selectedFiles.clear();
                    selectedFiles.addAll(validFiles);
                    updateFileList();
                    appendLog("✅ Dropped " + validFiles.size() + " audio file(s)\n");
                    success = true;
                } else {
                    appendLog("⚠️ No valid audio files found in drop\n");
                }
            }
            event.setDropCompleted(success);
            event.consume();

            dropZone.setStyle("-fx-border-color: #999; -fx-border-width: 2; -fx-border-style: dashed; " +
                    "-fx-background-color: #f5f5f5; -fx-padding: 30;");
        });
    }

    private void chooseFiles() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Select Audio Files");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Audio files",
                        "*.mp3", "*.wav", "*.m4a", "*.flac", "*.ogg", "*.aac")
        );
        List<File> files = chooser.showOpenMultipleDialog(getScene().getWindow());
        if (files != null && !files.isEmpty()) {
            selectedFiles.clear();
            selectedFiles.addAll(files);
            updateFileList();
            appendLog("✅ Selected " + files.size() + " file(s)\n");
        }
    }

    private void updateFileList() {
        fileListView.getItems().clear();
        for (File f : selectedFiles) {
            fileListView.getItems().add(f.getName());
        }
    }

    private void chooseOutputDirectory() {
        DirectoryChooser chooser = new DirectoryChooser();
        chooser.setTitle("Select Output Folder");
        File dir = chooser.showDialog(getScene().getWindow());
        if (dir != null) {
            outputDirectory = dir;
            appendLog("📁 Output folder: " + dir.getAbsolutePath() + "\n");
        }
    }

    private void updateQualityOptions() {
        // Update available quality options based on format
        String format = formatBox.getValue();
        if ("wav".equals(format) || "flac".equals(format)) {
            qualitySlider.setDisable(true);
            qualityLabel.setText("Lossless");
        } else {
            qualitySlider.setDisable(false);
            updateQualityLabel((int) qualitySlider.getValue());
        }
    }

    private void updateQualityLabel(int value) {
        String[] qualities = {"Economy (64 kbps)", "Standard (128 kbps)", "Good (192 kbps)", "Best (320 kbps)"};
        if (value >= 0 && value < qualities.length) {
            qualityLabel.setText(qualities[value]);
        }
    }

    private void convertFiles() {
        if (selectedFiles.isEmpty()) {
            appendLog("⚠️ Please select audio files first.\n");
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("No Files");
            alert.setHeaderText(null);
            alert.setContentText("Please select or drop audio files first.");
            alert.showAndWait();
            return;
        }

        if (outputDirectory == null) {
            appendLog("⚠️ Please select output folder first.\n");
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("No Output Folder");
            alert.setHeaderText(null);
            alert.setContentText("Please select an output folder first.");
            alert.showAndWait();
            return;
        }

        String format = formatBox.getValue();
        int quality = (int) qualitySlider.getValue();
        int[] bitrates = {64, 128, 192, 320};
        int bitrate = bitrates[quality];

        int sampleRate = sampleRateBox.getValue();
        int channels = "Mono".equals(channelsBox.getValue()) ? 1 : 2;
        boolean isConstantBitrate = constantBitrateBtn.isSelected();

        appendLog("\n🎬 Starting conversion...\n");
        appendLog("Format: " + format.toUpperCase() + " | Bitrate: " + bitrate + " kbps | " +
                "Sample Rate: " + sampleRate + " Hz | Channels: " + channels + "\n");
        appendLog("─".repeat(50) + "\n");

        controller.convertFiles(selectedFiles, format, bitrate, sampleRate, channels,
                isConstantBitrate, outputDirectory);
    }

    public void appendLog(String message) {
        logArea.appendText(message);
    }
    //
    public void showSuccess(int successCount, int failedCount) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Conversion Complete");
        alert.setHeaderText("Audio conversion finished!");

        String message = "✅ Successfully converted: " + successCount + " file(s)\n";
        if (failedCount > 0) {
            message += "❌ Failed: " + failedCount + " file(s)";
        }

        alert.setContentText(message);
        alert.showAndWait();
    }
}


