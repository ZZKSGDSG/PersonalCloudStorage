package com.example.personalcloudstorage.dto;

import java.time.LocalDateTime;

public class FileDTO {
    private Long id;
    private String filename;
    private long size;
    private String type;
    private Long userId;
    private String username;
    private LocalDateTime lastModified;
    private String shareLink;
    private LocalDateTime shareExpiry;
    private boolean isShared;
    private String filePath;

    public FileDTO() {}

    public FileDTO(Long id, String filename, long size, String type, Long userId, 
                   String username, LocalDateTime lastModified, String shareLink, LocalDateTime shareExpiry, boolean isShared, String filePath) {
        this.id = id;
        this.filename = filename;
        this.size = size;
        this.type = type;
        this.userId = userId;
        this.username = username;
        this.lastModified = lastModified;
        this.shareLink = shareLink;
        this.shareExpiry = shareExpiry;
        this.isShared = isShared;
        this.filePath = filePath;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

    public long getSize() {
        return size;
    }

    public void setSize(long size) {
        this.size = size;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public LocalDateTime getLastModified() {
        return lastModified;
    }

    public void setLastModified(LocalDateTime lastModified) {
        this.lastModified = lastModified;
    }

    public String getShareLink() {
        return shareLink;
    }

    public void setShareLink(String shareLink) {
        this.shareLink = shareLink;
    }

    public LocalDateTime getShareExpiry() {
        return shareExpiry;
    }

    public void setShareExpiry(LocalDateTime shareExpiry) {
        this.shareExpiry = shareExpiry;
    }

    public boolean isShared() {
        return isShared;
    }

    public void setShared(boolean shared) {
        isShared = shared;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }
}
