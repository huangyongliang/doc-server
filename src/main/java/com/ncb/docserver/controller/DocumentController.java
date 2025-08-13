package com.ncb.docserver.controller;

import com.ncb.docserver.entity.Document;
import com.ncb.docserver.service.DocumentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 文档控制器
 */
@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class DocumentController {
    
    private final DocumentService documentService;
    
    /**
     * 创建新文档
     */
    @PostMapping
    public ResponseEntity<Document> createDocument(@RequestBody Document document) {
        try {
            Document savedDocument = documentService.saveDocument(document);
            log.info("创建文档成功: {}", savedDocument.getTitle());
            return new ResponseEntity<>(savedDocument, HttpStatus.CREATED);
        } catch (Exception e) {
            log.error("创建文档失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 获取所有文档
     */
    @GetMapping
    public ResponseEntity<List<Document>> getAllDocuments() {
        try {
            List<Document> documents = documentService.findAllDocuments();
            return ResponseEntity.ok(documents);
        } catch (Exception e) {
            log.error("获取所有文档失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 根据ID获取文档
     */
    @GetMapping("/{id}")
    public ResponseEntity<Document> getDocumentById(@PathVariable Long id) {
        try {
            return documentService.findById(id)
                    .map(document -> ResponseEntity.ok(document))
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            log.error("获取文档失败，ID: {}, 错误: {}", id, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 根据标题搜索文档
     */
    @GetMapping("/search/title")
    public ResponseEntity<List<Document>> searchByTitle(@RequestParam String title) {
        try {
            List<Document> documents = documentService.findByTitle(title);
            return ResponseEntity.ok(documents);
        } catch (Exception e) {
            log.error("根据标题搜索文档失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 根据作者查找文档
     */
    @GetMapping("/search/author")
    public ResponseEntity<List<Document>> searchByAuthor(@RequestParam String author) {
        try {
            List<Document> documents = documentService.findByAuthor(author);
            return ResponseEntity.ok(documents);
        } catch (Exception e) {
            log.error("根据作者查找文档失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 根据关键词搜索文档
     */
    @GetMapping("/search/keyword")
    public ResponseEntity<List<Document>> searchByKeyword(@RequestParam String keyword) {
        try {
            List<Document> documents = documentService.searchByKeyword(keyword);
            return ResponseEntity.ok(documents);
        } catch (Exception e) {
            log.error("根据关键词搜索文档失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 获取最近创建的文档
     */
    @GetMapping("/recent")
    public ResponseEntity<List<Document>> getRecentDocuments() {
        try {
            List<Document> documents = documentService.findRecentDocuments();
            return ResponseEntity.ok(documents);
        } catch (Exception e) {
            log.error("获取最近文档失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 更新文档
     */
    @PutMapping("/{id}")
    public ResponseEntity<Document> updateDocument(@PathVariable Long id, @RequestBody Document documentDetails) {
        try {
            Document updatedDocument = documentService.updateDocument(id, documentDetails);
            log.info("更新文档成功: {}", updatedDocument.getTitle());
            return ResponseEntity.ok(updatedDocument);
        } catch (RuntimeException e) {
            log.error("更新文档失败: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("更新文档失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 删除文档
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDocument(@PathVariable Long id) {
        try {
            documentService.deleteDocument(id);
            log.info("删除文档成功，ID: {}", id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.error("删除文档失败: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("删除文档失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 根据状态查找文档
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Document>> getDocumentsByStatus(@PathVariable String status) {
        try {
            List<Document> documents = documentService.findByStatus(status);
            return ResponseEntity.ok(documents);
        } catch (Exception e) {
            log.error("根据状态查找文档失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
