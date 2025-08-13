package com.ncb.docserver.repository;

import com.ncb.docserver.entity.ReportTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * 报表模板数据访问层
 */
@Repository
public interface ReportTemplateRepository extends JpaRepository<ReportTemplate, Long> {
    
    /**
     * 根据模板ID查找
     */
    ReportTemplate findByTemplateId(String templateId);
    
    /**
     * 根据名称查找
     */
    List<ReportTemplate> findByNameContaining(String name);
    
    /**
     * 根据版本查找
     */
    List<ReportTemplate> findByVersion(String version);
    
    /**
     * 根据状态查找
     */
    List<ReportTemplate> findByStatus(String status);
    
    /**
     * 根据状态和名称查找
     */
    List<ReportTemplate> findByStatusAndNameContaining(String status, String name);
    
    /**
     * 查找所有活跃的模板
     */
    @Query("SELECT t FROM ReportTemplate t WHERE t.status = 'ACTIVE' ORDER BY t.moduleOrder, t.createdTime")
    List<ReportTemplate> findActiveTemplates();
    
    /**
     * 根据模块ID查找包含该模块的模板
     */
    @Query("SELECT DISTINCT t FROM ReportTemplate t JOIN t.modules m WHERE m.moduleId = :moduleId")
    List<ReportTemplate> findByModuleId(@Param("moduleId") String moduleId);
    
    /**
     * 根据元素ID查找包含该元素的模板
     */
    @Query("SELECT DISTINCT t FROM ReportTemplate t JOIN t.modules m JOIN m.elements e WHERE e.elementId = :elementId")
    List<ReportTemplate> findByElementId(@Param("elementId") String elementId);
    
    /**
     * 根据描述查找
     */
    List<ReportTemplate> findByDescriptionContaining(String description);
    
    /**
     * 检查templateId是否存在
     */
    boolean existsByTemplateId(String templateId);
    
    /**
     * 根据状态统计数量
     */
    long countByStatus(String status);
    
    /**
     * 根据版本统计数量
     */
    long countByVersion(String version);
    
    /**
     * 根据模块状态查找包含该状态模块的模板
     */
    @Query("SELECT DISTINCT t FROM ReportTemplate t JOIN t.modules m WHERE m.status = :moduleStatus")
    List<ReportTemplate> findByModulesStatus(@Param("moduleStatus") String moduleStatus);
}
