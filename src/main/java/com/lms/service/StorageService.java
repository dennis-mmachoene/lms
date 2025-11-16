package com.lms.service;

import com.mongodb.client.gridfs.model.GridFSFile;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.gridfs.GridFsOperations;
import org.springframework.data.mongodb.gridfs.GridFsTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class StorageService {
    
    private final GridFsTemplate gridFsTemplate;
    private final GridFsOperations gridFsOperations;
    
    public String uploadFile(MultipartFile file, String folder) throws IOException {
        if (file.isEmpty()) {
            throw new IllegalArgumentException("File is empty");
        }
        
        String fileName = generateFileName(file.getOriginalFilename());
        String fileId = folder + "/" + fileName;
        
        try (InputStream inputStream = file.getInputStream()) {
            gridFsTemplate.store(
                inputStream,
                fileId,
                file.getContentType()
            );
            
            log.info("File uploaded successfully to GridFS: {}", fileId);
            return fileId;
        } catch (IOException e) {
            log.error("Failed to upload file: {}", e.getMessage());
            throw new IOException("Failed to upload file: " + e.getMessage());
        }
    }
    
    public InputStream downloadFile(String fileId) throws IOException {
        GridFSFile gridFSFile = gridFsTemplate.findOne(new Query(Criteria.where("filename").is(fileId)));
        
        if (gridFSFile == null) {
            throw new IOException("File not found: " + fileId);
        }
        
        return gridFsOperations.getResource(gridFSFile).getInputStream();
    }
    
    public void deleteFile(String fileId) {
        if (fileId == null || fileId.isEmpty()) {
            return;
        }
        
        try {
            gridFsTemplate.delete(new Query(Criteria.where("filename").is(fileId)));
            log.info("File deleted successfully from GridFS: {}", fileId);
        } catch (Exception e) {
            log.error("Failed to delete file: {}", e.getMessage());
        }
    }
    
    private String generateFileName(String originalFilename) {
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        return UUID.randomUUID().toString() + extension;
    }
    
    public boolean isValidFileType(MultipartFile file, String[] allowedTypes) {
        String contentType = file.getContentType();
        if (contentType == null) {
            return false;
        }
        
        for (String type : allowedTypes) {
            if (contentType.startsWith(type)) {
                return true;
            }
        }
        return false;
    }
}