package com.ncb.docserver.service;

import com.ncb.docserver.entity.Document;
import com.ncb.docserver.repository.DocumentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

/**
 * 文档服务类
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class DocumentService {
    
    private final DocumentRepository documentRepository;
    
    /**
     * 保存文档
     */
    public Document saveDocument(Document document) {
        log.info("保存文档: {}", document.getTitle());
        return documentRepository.save(document);
    }
    
    /**
     * 根据ID查找文档
     */
    @Transactional(readOnly = true)
    public Optional<Document> findById(Long id) {
        return documentRepository.findById(id);
    }
    
    /**
     * 查找所有文档
     */
    @Transactional(readOnly = true)
    public List<Document> findAllDocuments() {
        return documentRepository.findAll();
    }
    
    /**
     * 根据标题搜索文档
     */
    @Transactional(readOnly = true)
    public List<Document> findByTitle(String title) {
        return documentRepository.findByTitleContaining(title);
    }
    
    /**
     * 根据作者查找文档
     */
    @Transactional(readOnly = true)
    public List<Document> findByAuthor(String author) {
        return documentRepository.findByAuthor(author);
    }
    
    /**
     * 根据关键词搜索文档
     */
    @Transactional(readOnly = true)
    public List<Document> searchByKeyword(String keyword) {
        return documentRepository.searchByKeyword(keyword);
    }
    
    /**
     * 查找最近创建的文档
     */
    @Transactional(readOnly = true)
    public List<Document> findRecentDocuments() {
        return documentRepository.findRecentDocuments();
    }
    
    /**
     * 更新文档
     */
    public Document updateDocument(Long id, Document documentDetails) {
        Optional<Document> existingDocument = documentRepository.findById(id);
        if (existingDocument.isPresent()) {
            Document document = existingDocument.get();
            document.setTitle(documentDetails.getTitle());
            document.setContent(documentDetails.getContent());
            document.setAuthor(documentDetails.getAuthor());
            document.setStatus(documentDetails.getStatus());
            document.setFilePath(documentDetails.getFilePath());
            log.info("更新文档: {}", document.getTitle());
            return documentRepository.save(document);
        } else {
            throw new RuntimeException("文档不存在，ID: " + id);
        }
    }
    
    /**
     * 删除文档
     */
    public void deleteDocument(Long id) {
        Optional<Document> document = documentRepository.findById(id);
        if (document.isPresent()) {
            log.info("删除文档: {}", document.get().getTitle());
            documentRepository.deleteById(id);
        } else {
            throw new RuntimeException("文档不存在，ID: " + id);
        }
    }
    
    /**
     * 根据状态查找文档
     */
    @Transactional(readOnly = true)
    public List<Document> findByStatus(String status) {
        return documentRepository.findByStatus(status);
    }
}
