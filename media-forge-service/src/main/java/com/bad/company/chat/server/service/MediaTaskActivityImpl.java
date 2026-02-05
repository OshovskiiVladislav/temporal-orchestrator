package com.bad.company.chat.server.service;

import com.bad.company.chat.server.activity.MediaTaskActivity;
import com.bad.company.media.generated.DownloadRequest;
import com.bad.company.media.generated.DownloadResponse;
import com.bad.company.media.generated.TranscribeRequest;
import com.bad.company.media.generated.TranscribeResponse;
import com.bad.company.media.generated.UploadRequest;
import com.bad.company.media.generated.WatermarkRequest;
import io.temporal.spring.boot.ActivityImpl;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.apache.commons.io.FileUtils;
import java.io.File;
import java.net.URL;
import java.util.concurrent.TimeUnit;

@Slf4j
@Component
@ActivityImpl
@RequiredArgsConstructor
public class MediaTaskActivityImpl implements MediaTaskActivity {

    private final MediaStorageService storageService;

    @Override
    public DownloadResponse download(DownloadRequest request) {
        String fileName = "video_" + System.currentTimeMillis() + ".mp4";
        File targetFile = new File(storageService.getWorkingDir(), fileName);

        try {
            log.info("Downloading file from: {} to: {}", request.getUrl(), targetFile.getAbsolutePath());

            FileUtils.copyURLToFile(new URL(request.getUrl()), targetFile, 15000, 60000);

            return DownloadResponse.newBuilder()
                    .setFilePath(targetFile.getAbsolutePath())
                    .build();

        } catch (Exception e) {
            log.error("Download failed for URL: {}", request.getUrl());
            throw new RuntimeException("Failed to download video: " + e.getMessage(), e);
        }
    }

    @Override
    public void applyWatermark(WatermarkRequest request) {
        String filePath = request.getFilePath();
        log.info("Applying watermark to: {}", filePath);

        String outputFilePath = filePath.replace(".mp4", "_wm.mp4");

        String[] ffmpegCommand = {
                "ffmpeg", "-i", filePath,
                "-vf", "drawtext=text='PROPERTY OF BAD COMPANY':x=(w-text_w)/2:y=(h-text_h)/2:fontsize=30:fontcolor=white@0.5",
                "-codec:a", "copy", outputFilePath, "-y"
        };

        try {
            Process process = new ProcessBuilder(ffmpegCommand).inheritIO().start();
            boolean finished = process.waitFor(5, TimeUnit.MINUTES);

            if (!finished || process.exitValue() != 0) {
                throw new RuntimeException("FFmpeg failed with exit code: " + (finished ? process.exitValue() : "timeout"));
            }

            new File(filePath).delete();
            new File(outputFilePath).renameTo(new File(filePath));

            log.info("Watermark applied successfully");
        } catch (Exception e) {
            log.error("FFmpeg error", e);
            throw new RuntimeException("Video processing failed", e);
        }
    }

    @Override
    public TranscribeResponse transcribeAudio(TranscribeRequest request) {
        String videoPath = request.getFilePath();
        log.info("Starting transcription for: {}", videoPath);

        String audioPath = storageService.extractAudio(videoPath);

        try {
            // Имитация работы движка распознавания
            String resultText = "Результат распознавания для файла: " + audioPath;

            return TranscribeResponse.newBuilder()
                    .setTranscript(resultText)
                    .build();
        } finally {
            new File(audioPath).delete();
        }
    }

    @Override
    public void upload(UploadRequest request) {
        String filePath = request.getFilePath();
        log.info("Uploading final file: {}", filePath);

        File file = new File(filePath);
        if (file.exists()) {
            log.info("File {} uploaded and cleaned up", file.getName());
            file.delete();
        }
    }

}
