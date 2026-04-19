package com.exam.service;

import org.springframework.web.multipart.MultipartFile;

public interface VideoStorageService {

    String PUBLIC_URL_PREFIX = "/files/videos/";

    /**
     * Saves multipart file under configured video directory. Returns public path e.g. /files/videos/uuid.mp4
     */
    String save(MultipartFile file);

    /**
     * Deletes file on disk if videoUrl is a local upload URL under this service.
     */
    void deleteIfLocal(String videoUrl);
}
