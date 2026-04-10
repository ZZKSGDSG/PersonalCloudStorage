package com.example.personalcloudstorage.controller;

import com.example.personalcloudstorage.model.Book;
import com.example.personalcloudstorage.service.BookService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/books")
@CrossOrigin(origins = {"http://localhost:5173", "http://localhost:5174", "http://localhost:5176"})
public class BookController {
    @Autowired
    private BookService bookService;
    
    private final String UPLOAD_DIR = "uploads/books/";
    
    @GetMapping
    public ResponseEntity<List<Book>> getBooks(@RequestParam Long userId) {
        List<Book> books = bookService.getBooksByUserId(userId);
        return ResponseEntity.ok(books);
    }
    
    @PostMapping
    public ResponseEntity<Map<String, Object>> uploadBook(
            @RequestParam String title,
            @RequestParam String author,
            @RequestParam Long userId,
            @RequestParam String username,
            @RequestParam MultipartFile file) {
        Map<String, Object> response = new HashMap<>();
        try {
            System.out.println("开始上传书籍: " + title);
            System.out.println("作者: " + author);
            System.out.println("用户ID: " + userId);
            if (file == null) {
                System.out.println("文件为空");
                response.put("error", "文件不能为空");
                return ResponseEntity.badRequest().body(response);
            }
            System.out.println("文件名: " + file.getOriginalFilename());
            System.out.println("文件大小: " + file.getSize());
            
            // 创建上传目录
            Path uploadPath = Paths.get(UPLOAD_DIR);
            System.out.println("上传目录: " + uploadPath);
            System.out.println("上传目录是否存在: " + Files.exists(uploadPath));
            if (!Files.exists(uploadPath)) {
                System.out.println("创建上传目录");
                try {
                    Files.createDirectories(uploadPath);
                    System.out.println("上传目录创建成功");
                } catch (IOException e) {
                    System.out.println("创建上传目录失败: " + e.getMessage());
                    e.printStackTrace();
                    response.put("error", "创建上传目录失败: " + e.getMessage());
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
                }
            }
            
            // 保存文件
            String fileName = file.getOriginalFilename();
            Path filePath = uploadPath.resolve(fileName);
            System.out.println("保存文件到: " + filePath);
            System.out.println("文件父目录是否存在: " + Files.exists(filePath.getParent()));
            try {
                Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
                System.out.println("文件保存成功: " + filePath);
            } catch (IOException e) {
                System.out.println("保存文件失败: " + e.getMessage());
                e.printStackTrace();
                response.put("error", "保存文件失败: " + e.getMessage());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
            
            // 获取绝对路径
            Path absolutePath = filePath.toAbsolutePath();
            System.out.println("保存文件到绝对路径: " + absolutePath);
            
            // 创建书籍对象
            Book book = new Book();
            book.setTitle(title);
            book.setAuthor(author);
            book.setUserId(userId);
            book.setUsername(username);
            book.setFilePath(absolutePath.toString());
            book.setProgress(0);
            
            // 保存到数据库
            System.out.println("保存书籍到数据库");
            try {
                Book savedBook = bookService.saveBook(book);
                System.out.println("书籍保存成功: " + savedBook.getId());
                response.put("book", savedBook);
                return ResponseEntity.status(HttpStatus.CREATED).body(response);
            } catch (Exception e) {
                System.out.println("保存书籍到数据库失败: " + e.getMessage());
                e.printStackTrace();
                response.put("error", "保存书籍到数据库失败: " + e.getMessage());
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
            }
        } catch (Exception e) {
            System.out.println("上传书籍失败: " + e.getMessage());
            e.printStackTrace();
            response.put("error", "上传失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Book> getBook(@PathVariable Long id) {
        return bookService.getBookById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Book> updateBook(@PathVariable Long id, @RequestBody Book book) {
        return bookService.getBookById(id)
                .map(existingBook -> {
                    book.setId(id);
                    Book updatedBook = bookService.updateBook(book);
                    return ResponseEntity.ok(updatedBook);
                })
                .orElse(ResponseEntity.notFound().build());
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable Long id) {
        if (bookService.getBookById(id).isPresent()) {
            bookService.deleteBook(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/content/{id}")
    public ResponseEntity<String> getBookContent(@PathVariable Long id) {
        Optional<Book> bookOptional = bookService.getBookById(id);
        if (bookOptional.isPresent()) {
            Book book = bookOptional.get();
            try {
                Path filePath = Paths.get(book.getFilePath());
                System.out.println("尝试读取文件: " + filePath);
                System.out.println("文件是否存在: " + Files.exists(filePath));
                String content = Files.readString(filePath);
                // 简单的文本转HTML处理
                content = content.replaceAll("\\n", "<br>");
                content = "<p>" + content + "</p>";
                return ResponseEntity.ok(content);
            } catch (IOException e) {
                System.out.println("读取文件失败: " + e.getMessage());
                e.printStackTrace();
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("无法读取书籍内容: " + e.getMessage());
            }
        }
        return ResponseEntity.notFound().build();
    }
    
    @GetMapping("/content/{id}/page/{page}")
    public ResponseEntity<Map<String, Object>> getBookContentByPage(@PathVariable Long id, @PathVariable int page) {
        Map<String, Object> response = new HashMap<>();
        try {
            System.out.println("获取书籍内容，书籍ID: " + id + "，页码: " + page);
            Optional<Book> bookOptional = bookService.getBookById(id);
            if (bookOptional.isPresent()) {
                Book book = bookOptional.get();
                System.out.println("找到书籍: " + book.getTitle());
                System.out.println("文件路径: " + book.getFilePath());
                
                try {
                    Path filePath = Paths.get(book.getFilePath());
                    System.out.println("尝试读取文件: " + filePath);
                    System.out.println("文件是否存在: " + Files.exists(filePath));
                    if (!Files.exists(filePath)) {
                        System.out.println("文件不存在: " + filePath);
                        response.put("error", "文件不存在: " + filePath);
                        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
                    }
                    System.out.println("文件存在，开始读取");
                    String content = Files.readString(filePath);
                    System.out.println("文件读取成功，长度: " + content.length() + " 字符");
                    
                    // 分页处理，每页500个字符
                    int pageSize = 500;
                    int totalLength = content.length();
                    int totalPages = (totalLength + pageSize - 1) / pageSize;
                    System.out.println("总页数: " + totalPages);
                    
                    if (page < 1) page = 1;
                    if (page > totalPages) page = totalPages;
                    
                    // 处理空文件或内容长度为0的情况
                    String pageContent;
                    if (totalLength == 0) {
                        pageContent = "<p>文件内容为空</p>";
                    } else {
                        int startIndex = (page - 1) * pageSize;
                        int endIndex = Math.min(startIndex + pageSize, totalLength);
                        pageContent = content.substring(startIndex, endIndex);
                        System.out.println("获取第 " + page + " 页，从 " + startIndex + " 到 " + endIndex);
                    }
                    
                    // 文本转HTML处理
                    pageContent = pageContent.replaceAll("\\n", "<br>");
                    pageContent = "<p>" + pageContent + "</p>";
                    
                    response.put("content", pageContent);
                    response.put("currentPage", page);
                    response.put("totalPages", totalPages);
                    response.put("totalLength", totalLength);
                    System.out.println("返回内容成功");
                    return ResponseEntity.ok(response);
                } catch (IOException e) {
                    System.out.println("读取文件失败: " + e.getMessage());
                    e.printStackTrace();
                    response.put("error", "无法读取书籍内容: " + e.getMessage());
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
                }
            } else {
                System.out.println("书籍不存在，ID: " + id);
                response.put("error", "书籍不存在");
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            System.out.println("获取书籍内容失败: " + e.getMessage());
            e.printStackTrace();
            response.put("error", "获取书籍内容失败: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
