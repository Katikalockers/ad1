package se233.audioconverter.model;

import net.bramp.ffmpeg.*;
import net.bramp.ffmpeg.builder.FFmpegBuilder;

import java.io.File;
import java.io.IOException;

public class ConversionTask implements Runnable {
    private final File inputFile;
    private final String targetFormat;
    private final int bitrate;
    private final int sampleRate;
    private final int channels;
    private final boolean isConstantBitrate;
    private final File outputDirectory;

    public ConversionTask(File inputFile, String targetFormat, int bitrate,
                          int sampleRate, int channels, boolean isConstantBitrate,
                          File outputDirectory) {
        this.inputFile = inputFile;
        this.targetFormat = targetFormat;
        this.bitrate = bitrate;
        this.sampleRate = sampleRate;
        this.channels = channels;
        this.isConstantBitrate = isConstantBitrate;
        this.outputDirectory = outputDirectory;
    }

    @Override
    public void run() {
        try {
            FFmpeg ffmpeg = new FFmpeg("ffmpeg");
            FFprobe ffprobe = new FFprobe("ffprobe");

            String outputName = outputDirectory.getAbsolutePath() + File.separator +
                    removeExtension(inputFile.getName()) + "." + targetFormat;

            // Create builder with input
            FFmpegBuilder builder = new FFmpegBuilder()
                    .setInput(inputFile.getAbsolutePath())
                    .overrideOutputFiles(true);

            // Add output with all settings
            if (targetFormat.equals("wav") || targetFormat.equals("flac")) {
                // Lossless formats
                builder.addOutput(outputName)
                        .setFormat(targetFormat)
                        .setAudioChannels(channels)
                        .setAudioSampleRate(sampleRate)
                        .done();
            } else if (targetFormat.equals("m4a")) {
                // M4A ต้องใช้ codec aac และ format ipod
                if (isConstantBitrate) {
                    builder.addOutput(outputName)
                            .setFormat("ipod")           // ใช้ ipod format สำหรับ m4a
                            .setAudioCodec("aac")        // ระบุ codec เป็น aac
                            .setAudioChannels(channels)
                            .setAudioSampleRate(sampleRate)
                            .setAudioBitRate(bitrate * 1000)
                            .done();
                } else {
                    int vbrQuality = mapBitrateToVBRQuality(bitrate);
                    builder.addOutput(outputName)
                            .setFormat("ipod")
                            .setAudioCodec("aac")
                            .setAudioChannels(channels)
                            .setAudioSampleRate(sampleRate)
                            .setAudioQuality(vbrQuality)
                            .done();
                }
            } else {
                // MP3 และ formats อื่นๆ
                if (isConstantBitrate) {
                    builder.addOutput(outputName)
                            .setFormat(targetFormat)
                            .setAudioChannels(channels)
                            .setAudioSampleRate(sampleRate)
                            .setAudioBitRate(bitrate * 1000)
                            .done();
                } else {
                    int vbrQuality = mapBitrateToVBRQuality(bitrate);
                    builder.addOutput(outputName)
                            .setFormat(targetFormat)
                            .setAudioChannels(channels)
                            .setAudioSampleRate(sampleRate)
                            .setAudioQuality(vbrQuality)
                            .done();
                }
            }

            // Execute the conversion
            FFmpegExecutor executor = new FFmpegExecutor(ffmpeg, ffprobe);
            executor.createJob(builder).run();

        } catch (IOException e) {
            throw new RuntimeException("FFmpeg not found or invalid: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("Conversion failed: " + e.getMessage(), e);
        }
    }

    private int mapBitrateToVBRQuality(int bitrate) {
        // MP3 VBR quality mapping (approximate)
        // Higher quality number = lower quality audio
        // 64 kbps -> quality 9
        // 128 kbps -> quality 5
        // 192 kbps -> quality 2
        // 320 kbps -> quality 0
        if (bitrate <= 64) return 9;
        if (bitrate <= 128) return 5;
        if (bitrate <= 192) return 2;
        return 0;
    }

    private String removeExtension(String fileName) {
        int index = fileName.lastIndexOf('.');
        return (index > 0) ? fileName.substring(0, index) : fileName;
    }
}

