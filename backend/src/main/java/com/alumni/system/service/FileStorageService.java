package com.alumni.system.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * Handles storage of uploaded files (profile pictures, resumes, event
 * banners) to the local filesystem under {@code app.upload.dir}. Returns a
 * relative URL path that the frontend can resolve against the API base URL.
 */
public interface FileStorageService {

    /**
     * Stores the file under the given subdirectory (e.g. "profile-pictures",
     * "resumes", "event-banners") with a generated unique filename.
     *
     * @return relative URL path, e.g. "/uploads/profile-pictures/abc123.jpg"
     */
    String storeFile(MultipartFile file, String subDirectory);

    void deleteFile(String relativeUrlPath);
}
