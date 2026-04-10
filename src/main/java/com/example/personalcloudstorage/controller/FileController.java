package com.example.personalcloudstorage.controller;

import com.example.personalcloudstorage.dto.FileDTO;
import com.example.personalcloudstorage.model.File;
import com.example.personalcloudstorage.service.FileService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.HashMap;
import java.util.ArrayList;
import java.util.List;
import jakarta.servlet.http.HttpServletRequest;

// Apache POI imports for Excel processing
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.apache.poi.hssf.usermodel.HSSFWorkbook;

@RestController
@RequestMapping("/api/file")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174", "http://localhost:5175", "http://localhost:5176"})
public class FileController {
    private static final Logger logger = LoggerFactory.getLogger(FileController.class);

    @Autowired
    private FileService fileService;

    // 上传文件
    @PostMapping("/upload")
    public ResponseEntity<?> uploadFile(@RequestParam("file") MultipartFile file, @RequestParam("userId") Long userId, 
                                       @RequestParam("username") String username, HttpServletRequest request) {
        logger.info("处理文件上传请求: userId={}", userId);
        logger.info("Content-Type: {}", request.getContentType());
        logger.info("是否为multipart请求: {}", request.getContentType() != null && request.getContentType().startsWith("multipart/"));
        
        try {
            if (file == null) {
                logger.error("文件为空");
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "文件为空");
                return ResponseEntity.badRequest().body(response);
            }
            
            logger.info("文件名: {}, 大小: {}, 类型: {}", file.getOriginalFilename(), file.getSize(), file.getContentType());
            logger.info("上传用户: {}", username);
            
            File uploadedFile = fileService.uploadFile(file, userId, username);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "文件上传成功");
            response.put("file", fileService.getFileInfo(uploadedFile.getId(), userId));
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("文件上传失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "文件上传失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 下载文件
    @GetMapping("/download/{fileId}")
    public ResponseEntity<?> downloadFile(@PathVariable Long fileId, @RequestParam Long userId) {
        logger.info("处理文件下载请求: fileId={}, userId={}", fileId, userId);
        
        try {
            File file = fileService.downloadFile(fileId, userId);
            
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + file.getFilename());
            headers.add(HttpHeaders.CONTENT_TYPE, file.getType());
            headers.add(HttpHeaders.CONTENT_LENGTH, String.valueOf(file.getSize()));
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(file.getContent());
        } catch (Exception e) {
            logger.error("文件下载失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "文件下载失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 获取文件列表（分页）- 使用DTO避免返回content
    @GetMapping("/list")
    public ResponseEntity<?> getFiles(@RequestParam Long userId, 
                                      @RequestParam(defaultValue = "0") int page, 
                                      @RequestParam(defaultValue = "10") int size) {
        logger.info("处理获取文件列表请求: userId={}, page={}, size={}", userId, page, size);
        
        try {
            Page<FileDTO> files = fileService.getFiles(userId, page, size);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "获取文件列表成功");
            response.put("files", files.getContent());
            response.put("totalElements", files.getTotalElements());
            response.put("totalPages", files.getTotalPages());
            response.put("currentPage", files.getNumber());
            response.put("pageSize", files.getSize());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("获取文件列表失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取文件列表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 搜索文件（模糊查询，分页）- 使用DTO避免返回content
    @GetMapping("/search")
    public ResponseEntity<?> searchFiles(@RequestParam Long userId, 
                                         @RequestParam String filename, 
                                         @RequestParam(defaultValue = "0") int page, 
                                         @RequestParam(defaultValue = "10") int size) {
        logger.info("处理搜索文件请求: userId={}, filename={}", userId, filename);
        
        try {
            Page<FileDTO> files = fileService.searchFiles(userId, filename, page, size);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "搜索文件成功");
            response.put("files", files.getContent());
            response.put("totalElements", files.getTotalElements());
            response.put("totalPages", files.getTotalPages());
            response.put("currentPage", files.getNumber());
            response.put("pageSize", files.getSize());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("搜索文件失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "搜索文件失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 删除文件
    @DeleteMapping("/delete/{fileId}")
    public ResponseEntity<?> deleteFile(@PathVariable Long fileId, @RequestParam Long userId) {
        logger.info("处理删除文件请求: fileId={}, userId={}", fileId, userId);
        
        try {
            fileService.deleteFile(fileId, userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "文件删除成功");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("文件删除失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "文件删除失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 获取文件信息 - 使用DTO避免返回content
    @GetMapping("/info/{fileId}")
    public ResponseEntity<?> getFileInfo(@PathVariable Long fileId, @RequestParam Long userId) {
        logger.info("处理获取文件信息请求: fileId={}, userId={}", fileId, userId);
        
        try {
            FileDTO file = fileService.getFileInfo(fileId, userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "获取文件信息成功");
            response.put("file", file);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("获取文件信息失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取文件信息失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 生成文件分享链接
    @PostMapping("/share")
    public ResponseEntity<?> generateShareLink(@RequestParam Long fileId, @RequestParam Long userId, 
                                             @RequestParam(required = false) String password, 
                                             @RequestParam(required = false) String expiry) {
        logger.info("处理生成文件分享链接请求: fileId={}, userId={}", fileId, userId);
        
        try {
            LocalDateTime expiryTime = null;
            if (expiry != null && !expiry.isEmpty()) {
                expiryTime = LocalDateTime.parse(expiry, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
            }
            
            FileDTO file = fileService.generateShareLink(fileId, userId, password, expiryTime);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "生成分享链接成功");
            response.put("file", file);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("生成分享链接失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "生成分享链接失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 获取已分享文件列表（分页）- 使用DTO避免返回content
    @GetMapping("/shared/list")
    public ResponseEntity<?> getSharedFiles(@RequestParam Long userId, 
                                            @RequestParam(defaultValue = "0") int page, 
                                            @RequestParam(defaultValue = "10") int size) {
        logger.info("处理获取已分享文件列表请求: userId={}", userId);
        
        try {
            Page<FileDTO> files = fileService.getSharedFiles(userId, page, size);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "获取已分享文件列表成功");
            response.put("files", files.getContent());
            response.put("totalElements", files.getTotalElements());
            response.put("totalPages", files.getTotalPages());
            response.put("currentPage", files.getNumber());
            response.put("pageSize", files.getSize());
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("获取已分享文件列表失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取已分享文件列表失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 通过分享链接获取文件
    @GetMapping("/share/{shareLink}")
    public ResponseEntity<?> getFileByShareLink(@PathVariable String shareLink, @RequestParam(required = false) String password) {
        logger.info("处理通过分享链接获取文件请求: shareLink={}", shareLink);
        
        try {
            File file = fileService.getFileByShareLink(shareLink, password);
            
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + file.getFilename());
            headers.add(HttpHeaders.CONTENT_TYPE, file.getType());
            headers.add(HttpHeaders.CONTENT_LENGTH, String.valueOf(file.getSize()));
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(file.getContent());
        } catch (Exception e) {
            logger.error("通过分享链接获取文件失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "通过分享链接获取文件失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 取消文件分享
    @DeleteMapping("/share/{fileId}")
    public ResponseEntity<?> cancelShare(@PathVariable Long fileId, @RequestParam Long userId) {
        logger.info("处理取消文件分享请求: fileId={}, userId={}", fileId, userId);
        
        try {
            fileService.cancelShare(fileId, userId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "取消文件分享成功");
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("取消文件分享失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "取消文件分享失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 获取文件统计信息
    @GetMapping("/stats")
    public ResponseEntity<?> getFileStats() {
        logger.info("处理获取文件统计信息请求");
        
        try {
            Map<String, Object> stats = fileService.getFileStats();
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "获取文件统计信息成功");
            response.put("stats", stats);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("获取文件统计信息失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "获取文件统计信息失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 预览文件
    @GetMapping("/preview/{fileId}")
    public ResponseEntity<?> previewFile(@PathVariable Long fileId, @RequestParam Long userId) {
        logger.info("处理文件预览请求: fileId={}, userId={}", fileId, userId);
        
        try {
            File file = fileService.downloadFile(fileId, userId);
            
            HttpHeaders headers = new HttpHeaders();
            headers.add(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=" + file.getFilename());
            
            String contentType = file.getType();
            if (contentType != null && contentType.startsWith("text/")) {
                contentType = contentType + "; charset=UTF-8";
            }
            
            headers.add(HttpHeaders.CONTENT_TYPE, contentType);
            headers.add(HttpHeaders.CONTENT_LENGTH, String.valueOf(file.getSize()));
            
            return ResponseEntity.ok()
                    .headers(headers)
                    .body(file.getContent());
        } catch (Exception e) {
            logger.error("文件预览失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "文件预览失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    // 预览Excel文件 - 转换为JSON格式返回
    @GetMapping("/preview/excel/{fileId}")
    public ResponseEntity<?> previewExcelFile(@PathVariable Long fileId, @RequestParam Long userId) {
        logger.info("处理Excel文件预览请求: fileId={}, userId={}", fileId, userId);
        
        try {
            File file = fileService.downloadFile(fileId, userId);
            
            String fileType = file.getType();
            if (fileType == null || (!fileType.contains("excel") && !fileType.contains("spreadsheet"))) {
                logger.error("文件不是Excel格式: {}", fileType);
                Map<String, Object> response = new HashMap<>();
                response.put("success", false);
                response.put("message", "文件不是Excel格式");
                return ResponseEntity.badRequest().body(response);
            }
            
            List<List<String>> excelData = readExcelFile(file.getContent(), file.getFilename());
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("message", "Excel文件预览成功");
            response.put("filename", file.getFilename());
            response.put("data", excelData);
            
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            logger.error("Excel文件预览失败", e);
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Excel文件预览失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    // 读取Excel文件内容
    private List<List<String>> readExcelFile(byte[] content, String filename) throws IOException {
        List<List<String>> data = new ArrayList<>();
        
        try (ByteArrayInputStream bis = new ByteArrayInputStream(content);
             Workbook workbook = filename.endsWith(".xlsx") ? new XSSFWorkbook(bis) : new HSSFWorkbook(bis)) {
            
            Sheet sheet = workbook.getSheetAt(0);
            
            for (Row row : sheet) {
                List<String> rowData = new ArrayList<>();
                
                for (Cell cell : row) {
                    String cellValue = getCellValueAsString(cell);
                    rowData.add(cellValue);
                }
                
                data.add(rowData);
            }
        }
        
        return data;
    }
    
    // 将单元格内容转换为字符串
    private String getCellValueAsString(Cell cell) {
        if (cell == null) {
            return "";
        }
        
        switch (cell.getCellType()) {
            case STRING:
                return cell.getStringCellValue();
            case NUMERIC:
                if (DateUtil.isCellDateFormatted(cell)) {
                    return cell.getDateCellValue().toString();
                } else {
                    return String.valueOf(cell.getNumericCellValue());
                }
            case BOOLEAN:
                return String.valueOf(cell.getBooleanCellValue());
            case FORMULA:
                return cell.getCellFormula();
            case BLANK:
                return "";
            default:
                return "";
        }
    }
}
