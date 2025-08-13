package com.ncb.docserver.repository;

import com.ncb.docserver.entity.ReportModule;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * 报表模块数据访问层
 */
@Repository
public interface ReportModuleRepository extends JpaRepository<ReportModule, Long> {
    
    /**
     * 根据模块ID查找
     */
    ReportModule findByModuleId(String moduleId);
    
    /**
     * 根据名称查找
     */
    List<ReportModule> findByNameContaining(String name);
    
    /**
     * 根据状态查找
     */
    List<ReportModule> findByStatus(String status);
    
    /**
     * 根据状态和名称查找
     */
    List<ReportModule> findByStatusAndNameContaining(String status, String name);
    
    /**
     * 根据描述查找
     */
    List<ReportModule> findByDescriptionContaining(String description);
    
    /**
     * 检查moduleId是否存在
     */
    boolean existsByModuleId(String moduleId);
    
    /**
     * 根据状态统计数量
     */
    long countByStatus(String status);
    
    /**
     * 查找所有活跃的模块
     */
    @Query("SELECT m FROM ReportModule m WHERE m.status = 'ACTIVE' ORDER BY m.elementOrder, m.createdTime")
    List<ReportModule> findActiveModules();
    
    /**
     * 根据元素ID查找包含该元素的模块
     */
    @Query("SELECT DISTINCT m FROM ReportModule m JOIN m.elements e WHERE e.elementId = :elementId")
    List<ReportModule> findByElementId(@Param("elementId") String elementId);
    
    /**
     * 根据元素类型查找包含该类型元素的模块
     */
    @Query("SELECT DISTINCT m FROM ReportModule m JOIN m.elements e WHERE e.type = :elementType")
    List<ReportModule> findByElementsType(@Param("elementType") String elementType);
}
