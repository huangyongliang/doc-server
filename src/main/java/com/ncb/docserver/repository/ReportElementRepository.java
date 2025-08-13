package com.ncb.docserver.repository;

import com.ncb.docserver.entity.ReportElement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * 报表元素数据访问层
 */
@Repository
public interface ReportElementRepository extends JpaRepository<ReportElement, Long> {
    
    /**
     * 根据元素ID查找
     */
    ReportElement findByElementId(String elementId);
    
    /**
     * 根据类型查找
     */
    List<ReportElement> findByType(String type);
    
    /**
     * 根据类型和描述关键词查找
     */
    List<ReportElement> findByTypeAndDescriptionContaining(String type, String description);
    
    /**
     * 根据描述关键词查找
     */
    @Query("SELECT e FROM ReportElement e WHERE e.description LIKE %:keyword%")
    List<ReportElement> findByDescriptionContaining(@Param("keyword") String keyword);
    
    /**
     * 查找所有活跃的元素（按创建时间排序）
     */
    @Query("SELECT e FROM ReportElement e ORDER BY e.createdTime DESC")
    List<ReportElement> findAllOrderByCreatedTime();
    
    /**
     * 根据类型查找并按创建时间排序
     */
    @Query("SELECT e FROM ReportElement e WHERE e.type = :type ORDER BY e.createdTime DESC")
    List<ReportElement> findByTypeOrderByCreatedTime(@Param("type") String type);
    
    /**
     * 检查元素ID是否已存在
     */
    boolean existsByElementId(String elementId);
    
    /**
     * 根据多个类型查找
     */
    @Query("SELECT e FROM ReportElement e WHERE e.type IN :types ORDER BY e.type, e.createdTime")
    List<ReportElement> findByTypeIn(@Param("types") List<String> types);
}