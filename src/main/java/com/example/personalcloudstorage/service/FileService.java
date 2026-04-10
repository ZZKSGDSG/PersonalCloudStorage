package com.example.personalcloudstorage.service;

import com.example.personalcloudstorage.dto.FileDTO;
import com.example.personalcloudstorage.model.File;
import com.example.personalcloudstorage.repository.FileRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class FileService {
    private static final Logger logger = LoggerFactory.getLogger(FileService.class);

    @Autowired
    private FileRepository fileRepository;

    // 转换为DTO，排除content字段
    private FileDTO convertToDTO(File file) {
        if (file == null) return null;
        return new FileDTO(
            file.getId(),
            file.getFilename(),
            file.getSize(),
            file.getType(),
            file.getUserId(),
            file.getUsername(),
            file.getLastModified(),
            file.getShareLink(),
            file.getShareExpiry(),
            file.isShared(),
            file.getFilePath()
        );
    }

    // 上传文件
    public File uploadFile(MultipartFile multipartFile, Long userId, String username) throws IOException {
        logger.info("开始文件上传: {}, 大小: {}", multipartFile.getOriginalFilename(), multipartFile.getSize());
        
        File file = new File();
        file.setFilename(multipartFile.getOriginalFilename());
        file.setSize(multipartFile.getSize());
        file.setType(multipartFile.getContentType());
        file.setContent(multipartFile.getBytes());
        file.setUserId(userId);
        file.setUsername(username);
        file.setLastModified(LocalDateTime.now());
        file.setFilePath("uploaded_files/" + multipartFile.getOriginalFilename());
        
        File savedFile = fileRepository.save(file);
        logger.info("文件上传成功，ID: {}", savedFile.getId());
        return savedFile;
    }

    // 下载文件
    public File downloadFile(Long fileId, Long userId) {
        logger.info("开始文件下载: fileId={}, userId={}", fileId, userId);
        
        File file = fileRepository.findByUserIdAndId(userId, fileId);
        if (file == null) {
            logger.error("文件不存在或无权限访问");
            throw new RuntimeException("文件不存在或无权限访问");
        }
        
        logger.info("文件下载成功: {}", file.getFilename());
        return file;
    }

    // 获取文件列表（分页）- 返回DTO避免加载content
    public Page<FileDTO> getFiles(Long userId, int page, int size) {
        logger.info("获取文件列表: userId={}, page={}, size={}", userId, page, size);
        
        Pageable pageable = PageRequest.of(page, size);
        Page<File> files = fileRepository.findByUserId(userId, pageable);
        
        List<FileDTO> dtoList = files.getContent().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
        
        logger.info("获取文件列表成功: 总数={}", files.getTotalElements());
        return new PageImpl<>(dtoList, pageable, files.getTotalElements());
    }

    // 搜索文件（模糊查询，分页）- 返回DTO避免加载content
    public Page<FileDTO> searchFiles(Long userId, String filename, int page, int size) {
        logger.info("搜索文件: userId={}, filename={}", userId, filename);
        
        Pageable pageable = PageRequest.of(page, size);
        Page<File> files = fileRepository.findByUserIdAndFilenameContaining(userId, filename, pageable);
        
        List<FileDTO> dtoList = files.getContent().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
        
        logger.info("搜索文件成功: 匹配数={}", files.getTotalElements());
        return new PageImpl<>(dtoList, pageable, files.getTotalElements());
    }

    // 删除文件
    public void deleteFile(Long fileId, Long userId) {
        logger.info("删除文件: fileId={}, userId={}", fileId, userId);
        
        File file = fileRepository.findByUserIdAndId(userId, fileId);
        if (file == null) {
            logger.error("文件不存在或无权限访问");
            throw new RuntimeException("文件不存在或无权限访问");
        }
        
        fileRepository.deleteByUserIdAndId(userId, fileId);
        logger.info("文件删除成功: {}", file.getFilename());
    }

    // 获取文件信息 - 返回DTO避免加载content
    public FileDTO getFileInfo(Long fileId, Long userId) {
        logger.info("获取文件信息: fileId={}, userId={}", fileId, userId);
        
        File file = fileRepository.findByUserIdAndId(userId, fileId);
        if (file == null) {
            logger.error("文件不存在或无权限访问");
            throw new RuntimeException("文件不存在或无权限访问");
        }
        
        logger.info("获取文件信息成功: {}", file.getFilename());
        return convertToDTO(file);
    }

    // 生成文件分享链接
    public FileDTO generateShareLink(Long fileId, Long userId, String password, LocalDateTime expiry) {
        logger.info("生成分享链接: fileId={}, userId={}", fileId, userId);
        
        File file = fileRepository.findByUserIdAndId(userId, fileId);
        if (file == null) {
            logger.error("文件不存在或无权限访问");
            throw new RuntimeException("文件不存在或无权限访问");
        }
        
        String shareLink = "share_" + System.currentTimeMillis() + "_" + (int)(Math.random() * 10000);
        file.setShareLink(shareLink);
        file.setSharePassword(password);
        file.setShareExpiry(expiry);
        file.setShared(true);
        
        File updatedFile = fileRepository.save(file);
        logger.info("生成分享链接成功: {}", shareLink);
        
        return convertToDTO(updatedFile);
    }

    // 获取已分享文件列表（分页）- 返回DTO避免加载content
    public Page<FileDTO> getSharedFiles(Long userId, int page, int size) {
        logger.info("获取已分享文件列表: userId={}", userId);
        
        Pageable pageable = PageRequest.of(page, size);
        Page<File> files = fileRepository.findByUserIdAndIsSharedTrue(userId, pageable);
        
        List<FileDTO> dtoList = files.getContent().stream()
            .map(this::convertToDTO)
            .collect(Collectors.toList());
        
        logger.info("获取已分享文件列表成功: 总数={}", files.getTotalElements());
        return new PageImpl<>(dtoList, pageable, files.getTotalElements());
    }

    // 通过分享链接获取文件
    public File getFileByShareLink(String shareLink, String password) {
        logger.info("通过分享链接获取文件: {}", shareLink);
        
        File file = fileRepository.findByShareLink(shareLink);
        if (file == null) {
            logger.error("分享链接无效或文件不存在");
            throw new RuntimeException("分享链接无效或文件不存在");
        }
        
        if (file.getShareExpiry() != null && file.getShareExpiry().isBefore(LocalDateTime.now())) {
            logger.error("分享链接已过期");
            throw new RuntimeException("分享链接已过期");
        }
        
        if (file.getSharePassword() != null && !file.getSharePassword().isEmpty() && 
            (password == null || !file.getSharePassword().equals(password))) {
            logger.error("分享密码错误");
            throw new RuntimeException("分享密码错误");
        }
        
        logger.info("通过分享链接获取文件成功: {}", file.getFilename());
        return file;
    }

    // 取消文件分享
    public void cancelShare(Long fileId, Long userId) {
        logger.info("取消文件分享: fileId={}, userId={}", fileId, userId);
        
        File file = fileRepository.findByUserIdAndId(userId, fileId);
        if (file == null) {
            logger.error("文件不存在或无权限访问");
            throw new RuntimeException("文件不存在或无权限访问");
        }
        
        file.setShareLink(null);
        file.setSharePassword(null);
        file.setShareExpiry(null);
        file.setShared(false);
        
        fileRepository.save(file);
        logger.info("取消文件分享成功: {}", file.getFilename());
    }

    // 获取文件统计信息
    public Map<String, Object> getFileStats() {
        logger.info("获取文件统计信息");
        
        long totalFiles = fileRepository.countAllFiles();
        Long totalStorageBytes = fileRepository.getTotalStorage();
        if (totalStorageBytes == null) {
            totalStorageBytes = 0L;
        }
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalFiles", totalFiles);
        stats.put("totalStorage", totalStorageBytes);
        
        logger.info("获取文件统计信息成功: 总文件数={}, 总存储量={} bytes", totalFiles, totalStorageBytes);
        return stats;
    }
}
