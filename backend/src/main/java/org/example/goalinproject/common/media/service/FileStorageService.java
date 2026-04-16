package org.example.goalinproject.common.media.service;

import org.springframework.web.multipart.MultipartFile;

public interface FileStorageService {
    String uploadFile( MultipartFile file, String folderName);

    String uploadFile(byte[] fileBytes, String folderName, String fileName);
}
