package com.ncb.docserver.repository;

import com.ncb.docserver.entity.Report;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * 报表数据访问层
 */
@Repository
public interface ReportRepository extends JpaRepository<Report, Long> {
    
    /**
     * 根据报表ID查找
     */
    Report findByReportId(String reportId);
    
    /**
     * 根据名称查找
     */
    List<Report> findByNameContaining(String name);
    
    /**
     * 根据状态查找
     */
    List<Report> findByStatus(String status);
    
    /**
     * 根据模板ID查找
     */
    @Query("SELECT r FROM Report r WHERE r.template.templateId = :templateId")
    List<Report> findByTemplateId(@Param("templateId") String templateId);
    
    /**
     * 根据模板名称查找
     */
    @Query("SELECT r FROM Report r WHERE r.template.name LIKE %:templateName%")
    List<Report> findByTemplateNameContaining(@Param("templateName") String templateName);
    
    /**
     * 根据状态和名称查找
     */
    List<Report> findByStatusAndNameContaining(String status, String name);
    
    /**
     * 查找所有活跃的报表
     */
    @Query("SELECT r FROM Report r WHERE r.status = 'ACTIVE' ORDER BY r.createdTime DESC")
    List<Report> findActiveReports();
    
    /**
     * 根据创建时间范围查找
     */
    @Query("SELECT r FROM Report r WHERE r.createdTime BETWEEN :startTime AND :endTime ORDER BY r.createdTime DESC")
    List<Report> findByCreatedTimeBetween(@Param("startTime") java.time.LocalDateTime startTime, 
                                        @Param("endTime") java.time.LocalDateTime endTime);
}
