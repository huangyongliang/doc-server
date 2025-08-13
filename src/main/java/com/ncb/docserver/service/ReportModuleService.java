package com.ncb.docserver.service;

import com.ncb.docserver.entity.ReportModule;
import com.ncb.docserver.entity.ReportElement;
import com.ncb.docserver.repository.ReportModuleRepository;
import com.ncb.docserver.repository.ReportElementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * ReportModule服务类
 * 提供ReportModule的业务逻辑
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ReportModuleService {

    private final ReportModuleRepository reportModuleRepository;
    private final ReportElementRepository reportElementRepository;

    /**
     * 创建ReportModule
     */
    public ReportModule createReportModule(ReportModule reportModule) {
        if (reportModule.getCreatedTime() == null) {
            reportModule.setCreatedTime(LocalDateTime.now());
        }
        if (reportModule.getUpdatedTime() == null) {
            reportModule.setUpdatedTime(LocalDateTime.now());
        }
        if (reportModule.getStatus() == null) {
            reportModule.setStatus("ACTIVE");
        }
        
        ReportModule savedModule = reportModuleRepository.save(reportModule);
        log.info("创建ReportModule成功: {}", savedModule.getModuleId());
        return savedModule;
    }

    /**
     * 根据ID获取ReportModule
     */
    @Transactional(readOnly = true)
    public Optional<ReportModule> getReportModuleById(Long id) {
        return reportModuleRepository.findById(id);
    }

    /**
     * 根据moduleId获取ReportModule
     */
    @Transactional(readOnly = true)
    public ReportModule getReportModuleByModuleId(String moduleId) {
        return reportModuleRepository.findByModuleId(moduleId);
    }

    /**
     * 获取所有ReportModule
     */
    @Transactional(readOnly = true)
    public List<ReportModule> getAllReportModules() {
        return reportModuleRepository.findAll();
    }

    /**
     * 根据状态获取ReportModule列表
     */
    @Transactional(readOnly = true)
    public List<ReportModule> getReportModulesByStatus(String status) {
        return reportModuleRepository.findByStatus(status);
    }

    /**
     * 根据描述搜索ReportModule
     */
    @Transactional(readOnly = true)
    public List<ReportModule> searchReportModulesByDescription(String description) {
        return reportModuleRepository.findByDescriptionContaining(description);
    }

    /**
     * 更新ReportModule
     */
    public ReportModule updateReportModule(Long id, ReportModule updateData) {
        Optional<ReportModule> existingModule = reportModuleRepository.findById(id);
        if (existingModule.isPresent()) {
            ReportModule module = existingModule.get();
            
            // 更新字段
            if (updateData.getName() != null) {
                module.setName(updateData.getName());
            }
            if (updateData.getDescription() != null) {
                module.setDescription(updateData.getDescription());
            }
            if (updateData.getStatus() != null) {
                module.setStatus(updateData.getStatus());
            }
            if (updateData.getElements() != null) {
                module.setElements(updateData.getElements());
            }
            
            module.setUpdatedTime(LocalDateTime.now());
            
            ReportModule updatedModule = reportModuleRepository.save(module);
            log.info("更新ReportModule成功: {}", updatedModule.getModuleId());
            return updatedModule;
        } else {
            throw new RuntimeException("ReportModule不存在: " + id);
        }
    }

    /**
     * 删除ReportModule
     */
    public void deleteReportModule(Long id) {
        if (reportModuleRepository.existsById(id)) {
            reportModuleRepository.deleteById(id);
            log.info("删除ReportModule成功: {}", id);
        } else {
            throw new RuntimeException("ReportModule不存在: " + id);
        }
    }

    /**
     * 检查moduleId是否存在
     */
    @Transactional(readOnly = true)
    public boolean existsByModuleId(String moduleId) {
        return reportModuleRepository.existsByModuleId(moduleId);
    }

    /**
     * 统计指定状态的ReportModule数量
     */
    @Transactional(readOnly = true)
    public long countByStatus(String status) {
        return reportModuleRepository.countByStatus(status);
    }

    /**
     * 添加ReportElement到ReportModule
     */
    public ReportModule addElementToModule(Long moduleId, Long elementId) {
        Optional<ReportModule> moduleOpt = reportModuleRepository.findById(moduleId);
        Optional<ReportElement> elementOpt = reportElementRepository.findById(elementId);
        
        if (moduleOpt.isPresent() && elementOpt.isPresent()) {
            ReportModule module = moduleOpt.get();
            ReportElement element = elementOpt.get();
            
            Set<ReportElement> elements = module.getElements();
            elements.add(element);
            module.setElements(elements);
            module.setUpdatedTime(LocalDateTime.now());
            
            ReportModule updatedModule = reportModuleRepository.save(module);
            log.info("添加ReportElement到ReportModule成功: moduleId={}, elementId={}", moduleId, elementId);
            return updatedModule;
        } else {
            throw new RuntimeException("ReportModule或ReportElement不存在");
        }
    }

    /**
     * 从ReportModule移除ReportElement
     */
    public ReportModule removeElementFromModule(Long moduleId, Long elementId) {
        Optional<ReportModule> moduleOpt = reportModuleRepository.findById(moduleId);
        
        if (moduleOpt.isPresent()) {
            ReportModule module = moduleOpt.get();
            Set<ReportElement> elements = module.getElements();
            
            elements = elements.stream()
                    .filter(element -> !element.getId().equals(elementId))
                    .collect(Collectors.toSet());
            
            module.setElements(elements);
            module.setUpdatedTime(LocalDateTime.now());
            
            ReportModule updatedModule = reportModuleRepository.save(module);
            log.info("从ReportModule移除ReportElement成功: moduleId={}, elementId={}", moduleId, elementId);
            return updatedModule;
        } else {
            throw new RuntimeException("ReportModule不存在: " + moduleId);
        }
    }

    /**
     * 获取ReportModule包含的所有ReportElement
     */
    @Transactional(readOnly = true)
    public Set<ReportElement> getModuleElements(Long moduleId) {
        Optional<ReportModule> moduleOpt = reportModuleRepository.findById(moduleId);
        if (moduleOpt.isPresent()) {
            return moduleOpt.get().getElements();
        } else {
            throw new RuntimeException("ReportModule不存在: " + moduleId);
        }
    }

    /**
     * 根据ReportElement类型获取包含该类型元素的ReportModule
     */
    @Transactional(readOnly = true)
    public List<ReportModule> getModulesByElementType(String elementType) {
        return reportModuleRepository.findByElementsType(elementType);
    }
}
