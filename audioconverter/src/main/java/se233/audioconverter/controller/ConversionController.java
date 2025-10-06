package se233.audioconverter.controller;

import javafx.application.Platform;
import se233.audioconverter.view.MainView;
import se233.audioconverter.model.ConversionTask;

import java.io.File;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ConversionController {
    private final MainView view;
    private final ExecutorService executor = Executors.newFixedThreadPool(2);

    public ConversionController(MainView view) {
        this.view = view;
    }

    public void convertFiles(List<File> files, String targetFormat, int bitrate,
                             int sampleRate, int channels, boolean isConstantBitrate,
                             File outputDirectory) {
        executor.submit(() -> {
            int success = 0;
            int failed = 0;

            for (File file : files) {
                ConversionTask task = new ConversionTask(
                        file, targetFormat, bitrate, sampleRate, channels,
                        isConstantBitrate, outputDirectory
                );

                try {
                    task.run();
                    success++;
                } catch (Exception e) {
                    failed++;
                    e.printStackTrace(); // Log error to console
                }
            }

            final int totalSuccess = success;
            final int totalFailed = failed;

            Platform.runLater(() -> {
                view.showSuccess(totalSuccess, totalFailed);
            });
        });
    }

    public void shutdown() {
        executor.shutdown();
    }
}
