package com.exam.service.impl;

import com.exam.common.BizException;
import com.exam.config.ExamStorageProperties;
import com.exam.service.VideoStorageService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class VideoStorageServiceImpl implements VideoStorageService {

    private static final Set<String> ALLOWED_EXT = Set.of("mp4", "webm", "ogg", "mov", "m4v");

    private final ExamStorageProperties storageProperties;

    @Override
    public String save(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BizException("请选择视频文件");
        }
        String ext = resolveExtension(file);
        if (ext.isEmpty() || !ALLOWED_EXT.contains(ext)) {
            throw new BizException("不支持的视频格式，允许: mp4, webm, ogg, mov, m4v");
        }
        String name = UUID.randomUUID() + "." + ext;
        Path dir = storageProperties.resolvedVideoPath();
        Path target = dir.resolve(name).normalize();
        if (!target.startsWith(dir)) {
            throw new BizException("非法存储路径");
        }
        try {
            file.transferTo(target);
        } catch (IOException e) {
            log.error("[视频存储] 写入磁盘失败 | targetPath={} | originalFilename={}", target, file.getOriginalFilename(), e);
            throw new BizException("文件保存失败: " + e.getMessage());
        }
        String url = VideoStorageService.PUBLIC_URL_PREFIX + name;
        log.info("[视频存储] 文件保存成功 | 存储路径={} | 访问路径={}", target, url);
        return url;
    }

    private String resolveExtension(MultipartFile file) {
        String orig = file.getOriginalFilename();
        if (orig != null && orig.contains(".")) {
            String e = orig.substring(orig.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT).trim();
            if (!e.isEmpty() && ALLOWED_EXT.contains(e)) {
                return e;
            }
        }
        String ct = file.getContentType();
        if (ct == null) {
            return "";
        }
        return switch (ct.toLowerCase(Locale.ROOT)) {
            case "video/mp4" -> "mp4";
            case "video/webm" -> "webm";
            case "video/ogg" -> "ogg";
            case "video/quicktime" -> "mov";
            case "video/x-m4v" -> "m4v";
            default -> "";
        };
    }

    @Override
    public void deleteIfLocal(String videoUrl) {
        if (videoUrl == null || !videoUrl.startsWith(VideoStorageService.PUBLIC_URL_PREFIX)) {
            return;
        }
        String relative = videoUrl.substring(VideoStorageService.PUBLIC_URL_PREFIX.length());
        if (relative.isBlank() || relative.contains("..") || relative.contains("/") || relative.contains("\\")) {
            return;
        }
        Path dir = storageProperties.resolvedVideoPath();
        Path target = dir.resolve(relative).normalize();
        if (!target.startsWith(dir)) {
            return;
        }
        try {
            boolean existed = Files.exists(target);
            Files.deleteIfExists(target);
            if (existed) {
                log.info("[视频存储] 已删除本地文件 | path={}", target);
            }
        } catch (IOException ex) {
            log.warn("[视频存储] 删除本地文件失败 | path={} | message={}", target, ex.getMessage());
        }
    }
}
