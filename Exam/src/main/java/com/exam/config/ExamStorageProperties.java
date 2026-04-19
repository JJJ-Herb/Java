package com.exam.config;

import jakarta.annotation.PostConstruct;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Data
@Component
@ConfigurationProperties(prefix = "exam.storage")
public class ExamStorageProperties {

    /**
     * Directory for uploaded video files (relative to working directory or absolute).
     */
    private String videoDir = "./storage/videos";

    @PostConstruct
    public void ensureVideoDir() throws IOException {
        Files.createDirectories(resolvedVideoPath());
    }

    public Path resolvedVideoPath() {
        return Paths.get(videoDir).toAbsolutePath().normalize();
    }
}
