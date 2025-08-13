package com.ncb.docserver.repository;

import com.ncb.docserver.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * 文档数据访问层
 */
@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {
    
    /**
     * 根据标题查找文档
     */
    List<Document> findByTitleContaining(String title);
    
    /**
     * 根据作者查找文档
     */
    List<Document> findByAuthor(String author);
    
    /**
     * 根据状态查找文档
     */
    List<Document> findByStatus(String status);
    
    /**
     * 根据标题和作者查找文档
     */
    List<Document> findByTitleContainingAndAuthor(String title, String author);
    
    /**
     * 自定义查询：查找最近创建的文档
     */
    @Query("SELECT d FROM Document d ORDER BY d.createdTime DESC")
    List<Document> findRecentDocuments();
    
    /**
     * 自定义查询：根据关键词搜索文档
     */
    @Query("SELECT d FROM Document d WHERE d.title LIKE %:keyword% OR d.content LIKE %:keyword%")
    List<Document> searchByKeyword(@Param("keyword") String keyword);
}
