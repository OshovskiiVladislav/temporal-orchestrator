package com.bad.company.chat.server.service;

import jakarta.annotation.PostConstruct;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class MediaStorageService {

    @Getter
    @Value("${app.media.working-dir:./temp_media/}")
    private String workingDir;

    @PostConstruct
    public void init() {
        Path path = Paths.get(workingDir);
        try {
            if (!Files.exists(path)) {
                Files.createDirectories(path);
                log.info("Created working directory: {}", path.toAbsolutePath());
            } else {
                log.info("Working directory already exists: {}", path.toAbsolutePath());
                cleanDirectory(path);
            }
        } catch (IOException e) {
            throw new RuntimeException("Could not initialize storage", e);
        }
    }

    /**
     * Cleaning up old files at startup
     */
    private void cleanDirectory(Path path) throws IOException {
        log.info("Cleaning up old files in {}", workingDir);
        Files.walk(path)
                .filter(Files::isRegularFile)
                .map(Path::toFile)
                .forEach(File::delete);
    }

    /**
     *  Command FFmpeg:
     *   -i: входной файл
     *   -ar 16000: частота дискретизации
     *   -ac 1: моно-канал
     *   -y: перезаписать если файл существует
     */
    public String extractAudio(String videoPath) {
        String audioPath = videoPath.replace(".mp4", ".wav");
        log.info("Extracting audio from {} to {}", videoPath, audioPath);


        String[] command = {
                "ffmpeg", "-i", videoPath,
                "-ar", "16000",
                "-ac", "1",
                audioPath, "-y"
        };

        try {
            Process process = new ProcessBuilder(command)
                    .redirectErrorStream(true)
                    .start();

            boolean finished = process.waitFor(5, TimeUnit.MINUTES);

            if (!finished || process.exitValue() != 0) {
                log.error("FFmpeg extraction failed with exit code: {}", process.exitValue());
                throw new RuntimeException("FFmpeg failed to extract audio");
            }

            return audioPath;
        } catch (Exception e) {
            log.error("Error during FFmpeg execution", e);
            throw new RuntimeException("Failed to process video file", e);
        }
    }
    
}
