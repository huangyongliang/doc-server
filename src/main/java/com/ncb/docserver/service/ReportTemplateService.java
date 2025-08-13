package com.ncb.docserver.service;

import com.ncb.docserver.entity.ReportTemplate;
import com.ncb.docserver.entity.ReportModule;
import com.ncb.docserver.repository.ReportTemplateRepository;
import com.ncb.docserver.repository.ReportModuleRepository;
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
 * ReportTemplate服务类
 * 提供ReportTemplate的业务逻辑
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ReportTemplateService {

    private final ReportTemplateRepository reportTemplateRepository;
    private final ReportModuleRepository reportModuleRepository;

    /**
     * 创建ReportTemplate
     */
    public ReportTemplate createReportTemplate(ReportTemplate reportTemplate) {
        if (reportTemplate.getCreatedTime() == null) {
            reportTemplate.setCreatedTime(LocalDateTime.now());
        }
        if (reportTemplate.getUpdatedTime() == null) {
            reportTemplate.setUpdatedTime(LocalDateTime.now());
        }
        if (reportTemplate.getStatus() == null) {
            reportTemplate.setStatus("ACTIVE");
        }
        if (reportTemplate.getVersion() == null) {
            reportTemplate.setVersion("1.0");
        }
        
        ReportTemplate savedTemplate = reportTemplateRepository.save(reportTemplate);
        log.info("创建ReportTemplate成功: {}", savedTemplate.getTemplateId());
        return savedTemplate;
    }

    /**
     * 根据ID获取ReportTemplate
     */
    @Transactional(readOnly = true)
    public Optional<ReportTemplate> getReportTemplateById(Long id) {
        return reportTemplateRepository.findById(id);
    }

    /**
     * 根据templateId获取ReportTemplate
     */
    @Transactional(readOnly = true)
    public ReportTemplate getReportTemplateByTemplateId(String templateId) {
        return reportTemplateRepository.findByTemplateId(templateId);
    }

    /**
     * 获取所有ReportTemplate
     */
    @Transactional(readOnly = true)
    public List<ReportTemplate> getAllReportTemplates() {
        return reportTemplateRepository.findAll();
    }

    /**
     * 根据状态获取ReportTemplate列表
     */
    @Transactional(readOnly = true)
    public List<ReportTemplate> getReportTemplatesByStatus(String status) {
        return reportTemplateRepository.findByStatus(status);
    }

    /**
     * 根据名称搜索ReportTemplate
     */
    @Transactional(readOnly = true)
    public List<ReportTemplate> searchReportTemplatesByName(String name) {
        return reportTemplateRepository.findByNameContaining(name);
    }

    /**
     * 根据描述搜索ReportTemplate
     */
    @Transactional(readOnly = true)
    public List<ReportTemplate> searchReportTemplatesByDescription(String description) {
        return reportTemplateRepository.findByDescriptionContaining(description);
    }

    /**
     * 根据版本获取ReportTemplate
     */
    @Transactional(readOnly = true)
    public List<ReportTemplate> getReportTemplatesByVersion(String version) {
        return reportTemplateRepository.findByVersion(version);
    }

    /**
     * 更新ReportTemplate
     */
    public ReportTemplate updateReportTemplate(Long id, ReportTemplate updateData) {
        Optional<ReportTemplate> existingTemplate = reportTemplateRepository.findById(id);
        if (existingTemplate.isPresent()) {
            ReportTemplate template = existingTemplate.get();
            
            // 更新字段
            if (updateData.getName() != null) {
                template.setName(updateData.getName());
            }
            if (updateData.getDescription() != null) {
                template.setDescription(updateData.getDescription());
            }
            if (updateData.getVersion() != null) {
                template.setVersion(updateData.getVersion());
            }
            if (updateData.getStatus() != null) {
                template.setStatus(updateData.getStatus());
            }
            if (updateData.getModules() != null) {
                template.setModules(updateData.getModules());
            }
            
            template.setUpdatedTime(LocalDateTime.now());
            
            ReportTemplate updatedTemplate = reportTemplateRepository.save(template);
            log.info("更新ReportTemplate成功: {}", updatedTemplate.getTemplateId());
            return updatedTemplate;
        } else {
            throw new RuntimeException("ReportTemplate不存在: " + id);
        }
    }

    /**
     * 删除ReportTemplate
     */
    public void deleteReportTemplate(Long id) {
        if (reportTemplateRepository.existsById(id)) {
            reportTemplateRepository.deleteById(id);
            log.info("删除ReportTemplate成功: {}", id);
        } else {
            throw new RuntimeException("ReportTemplate不存在: " + id);
        }
    }

    /**
     * 检查templateId是否存在
     */
    @Transactional(readOnly = true)
    public boolean existsByTemplateId(String templateId) {
        return reportTemplateRepository.existsByTemplateId(templateId);
    }

    /**
     * 统计指定状态的ReportTemplate数量
     */
    @Transactional(readOnly = true)
    public long countByStatus(String status) {
        return reportTemplateRepository.countByStatus(status);
    }

    /**
     * 统计指定版本的ReportTemplate数量
     */
    @Transactional(readOnly = true)
    public long countByVersion(String version) {
        return reportTemplateRepository.countByVersion(version);
    }

    /**
     * 添加ReportModule到ReportTemplate
     */
    public ReportTemplate addModuleToTemplate(Long templateId, Long moduleId) {
        Optional<ReportTemplate> templateOpt = reportTemplateRepository.findById(templateId);
        Optional<ReportModule> moduleOpt = reportModuleRepository.findById(moduleId);
        
        if (templateOpt.isPresent() && moduleOpt.isPresent()) {
            ReportTemplate template = templateOpt.get();
            ReportModule module = moduleOpt.get();
            
            Set<ReportModule> modules = template.getModules();
            modules.add(module);
            template.setModules(modules);
            template.setUpdatedTime(LocalDateTime.now());
            
            ReportTemplate updatedTemplate = reportTemplateRepository.save(template);
            log.info("添加ReportModule到ReportTemplate成功: templateId={}, moduleId={}", templateId, moduleId);
            return updatedTemplate;
        } else {
            throw new RuntimeException("ReportTemplate或ReportModule不存在");
        }
    }

    /**
     * 从ReportTemplate移除ReportModule
     */
    public ReportTemplate removeModuleFromTemplate(Long templateId, Long moduleId) {
        Optional<ReportTemplate> templateOpt = reportTemplateRepository.findById(templateId);
        
        if (templateOpt.isPresent()) {
            ReportTemplate template = templateOpt.get();
            Set<ReportModule> modules = template.getModules();
            
            modules = modules.stream()
                    .filter(module -> !module.getId().equals(moduleId))
                    .collect(Collectors.toSet());
            
            template.setModules(modules);
            template.setUpdatedTime(LocalDateTime.now());
            
            ReportTemplate updatedTemplate = reportTemplateRepository.save(template);
            log.info("从ReportTemplate移除ReportModule成功: templateId={}, moduleId={}", templateId, moduleId);
            return updatedTemplate;
        } else {
            throw new RuntimeException("ReportTemplate不存在: " + templateId);
        }
    }

    /**
     * 获取ReportTemplate包含的所有ReportModule
     */
    @Transactional(readOnly = true)
    public Set<ReportModule> getTemplateModules(Long templateId) {
        Optional<ReportTemplate> templateOpt = reportTemplateRepository.findById(templateId);
        if (templateOpt.isPresent()) {
            return templateOpt.get().getModules();
        } else {
            throw new RuntimeException("ReportTemplate不存在: " + templateId);
        }
    }

    /**
     * 根据ReportModule状态获取包含该状态模块的ReportTemplate
     */
    @Transactional(readOnly = true)
    public List<ReportTemplate> getTemplatesByModuleStatus(String moduleStatus) {
        return reportTemplateRepository.findByModulesStatus(moduleStatus);
    }

    /**
     * 获取活跃的ReportTemplate列表
     */
    @Transactional(readOnly = true)
    public List<ReportTemplate> getActiveTemplates() {
        return reportTemplateRepository.findActiveTemplates();
    }
}
