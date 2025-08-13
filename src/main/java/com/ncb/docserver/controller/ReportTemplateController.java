package com.ncb.docserver.controller;

import com.ncb.docserver.entity.ReportTemplate;
import com.ncb.docserver.entity.ReportModule;
import com.ncb.docserver.service.ReportTemplateService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * ReportTemplate控制器
 * 提供ReportTemplate的REST API
 */
@RestController
@RequestMapping("/api/report-templates")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ReportTemplateController {

    private final ReportTemplateService reportTemplateService;

    /**
     * 创建ReportTemplate
     */
    @PostMapping
    public ResponseEntity<ReportTemplate> createReportTemplate(@RequestBody ReportTemplate reportTemplate) {
        try {
            ReportTemplate createdTemplate = reportTemplateService.createReportTemplate(reportTemplate);
            log.info("创建ReportTemplate成功: {}", createdTemplate.getTemplateId());
            return new ResponseEntity<>(createdTemplate, HttpStatus.CREATED);
        } catch (Exception e) {
            log.error("创建ReportTemplate失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * 根据ID获取ReportTemplate
     */
    @GetMapping("/{id}")
    public ResponseEntity<ReportTemplate> getReportTemplateById(@PathVariable Long id) {
        Optional<ReportTemplate> template = reportTemplateService.getReportTemplateById(id);
        if (template.isPresent()) {
            return ResponseEntity.ok(template.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 根据templateId获取ReportTemplate
     */
    @GetMapping("/template-id/{templateId}")
    public ResponseEntity<ReportTemplate> getReportTemplateByTemplateId(@PathVariable String templateId) {
        ReportTemplate template = reportTemplateService.getReportTemplateByTemplateId(templateId);
        if (template != null) {
            return ResponseEntity.ok(template);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 获取所有ReportTemplate
     */
    @GetMapping
    public ResponseEntity<List<ReportTemplate>> getAllReportTemplates() {
        List<ReportTemplate> templates = reportTemplateService.getAllReportTemplates();
        return ResponseEntity.ok(templates);
    }

    /**
     * 根据状态获取ReportTemplate列表
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<ReportTemplate>> getReportTemplatesByStatus(@PathVariable String status) {
        List<ReportTemplate> templates = reportTemplateService.getReportTemplatesByStatus(status);
        return ResponseEntity.ok(templates);
    }

    /**
     * 根据名称搜索ReportTemplate
     */
    @GetMapping("/search/name")
    public ResponseEntity<List<ReportTemplate>> searchReportTemplatesByName(@RequestParam String name) {
        List<ReportTemplate> templates = reportTemplateService.searchReportTemplatesByName(name);
        return ResponseEntity.ok(templates);
    }

    /**
     * 根据描述搜索ReportTemplate
     */
    @GetMapping("/search/description")
    public ResponseEntity<List<ReportTemplate>> searchReportTemplatesByDescription(@RequestParam String description) {
        List<ReportTemplate> templates = reportTemplateService.searchReportTemplatesByDescription(description);
        return ResponseEntity.ok(templates);
    }

    /**
     * 根据版本获取ReportTemplate
     */
    @GetMapping("/version/{version}")
    public ResponseEntity<List<ReportTemplate>> getReportTemplatesByVersion(@PathVariable String version) {
        List<ReportTemplate> templates = reportTemplateService.getReportTemplatesByVersion(version);
        return ResponseEntity.ok(templates);
    }

    /**
     * 更新ReportTemplate
     */
    @PutMapping("/{id}")
    public ResponseEntity<ReportTemplate> updateReportTemplate(@PathVariable Long id, @RequestBody ReportTemplate updateData) {
        try {
            ReportTemplate updatedTemplate = reportTemplateService.updateReportTemplate(id, updateData);
            log.info("更新ReportTemplate成功: {}", updatedTemplate.getTemplateId());
            return ResponseEntity.ok(updatedTemplate);
        } catch (RuntimeException e) {
            log.error("更新ReportTemplate失败: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("更新ReportTemplate失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 删除ReportTemplate
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReportTemplate(@PathVariable Long id) {
        try {
            reportTemplateService.deleteReportTemplate(id);
            log.info("删除ReportTemplate成功: {}", id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.error("删除ReportTemplate失败: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("删除ReportTemplate失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 检查templateId是否存在
     */
    @GetMapping("/exists/{templateId}")
    public ResponseEntity<String> checkTemplateIdExists(@PathVariable String templateId) {
        boolean exists = reportTemplateService.existsByTemplateId(templateId);
        return ResponseEntity.ok(String.valueOf(exists));
    }

    /**
     * 统计指定状态的ReportTemplate数量
     */
    @GetMapping("/count/status/{status}")
    public ResponseEntity<String> countByStatus(@PathVariable String status) {
        long count = reportTemplateService.countByStatus(status);
        return ResponseEntity.ok(String.valueOf(count));
    }

    /**
     * 统计指定版本的ReportTemplate数量
     */
    @GetMapping("/count/version/{version}")
    public ResponseEntity<String> countByVersion(@PathVariable String version) {
        long count = reportTemplateService.countByVersion(version);
        return ResponseEntity.ok(String.valueOf(count));
    }

    /**
     * 添加ReportModule到ReportTemplate
     */
    @PostMapping("/{templateId}/modules/{moduleId}")
    public ResponseEntity<ReportTemplate> addModuleToTemplate(@PathVariable Long templateId, @PathVariable Long moduleId) {
        try {
            ReportTemplate updatedTemplate = reportTemplateService.addModuleToTemplate(templateId, moduleId);
            log.info("添加ReportModule到ReportTemplate成功: templateId={}, moduleId={}", templateId, moduleId);
            return ResponseEntity.ok(updatedTemplate);
        } catch (RuntimeException e) {
            log.error("添加ReportModule到ReportTemplate失败: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("添加ReportModule到ReportTemplate失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 从ReportTemplate移除ReportModule
     */
    @DeleteMapping("/{templateId}/modules/{moduleId}")
    public ResponseEntity<ReportTemplate> removeModuleFromTemplate(@PathVariable Long templateId, @PathVariable Long moduleId) {
        try {
            ReportTemplate updatedTemplate = reportTemplateService.removeModuleFromTemplate(templateId, moduleId);
            log.info("从ReportTemplate移除ReportModule成功: templateId={}, moduleId={}", templateId, moduleId);
            return ResponseEntity.ok(updatedTemplate);
        } catch (RuntimeException e) {
            log.error("从ReportTemplate移除ReportModule失败: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("从ReportTemplate移除ReportModule失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 获取ReportTemplate包含的所有ReportModule
     */
    @GetMapping("/{templateId}/modules")
    public ResponseEntity<Set<ReportModule>> getTemplateModules(@PathVariable Long templateId) {
        try {
            Set<ReportModule> modules = reportTemplateService.getTemplateModules(templateId);
            return ResponseEntity.ok(modules);
        } catch (RuntimeException e) {
            log.error("获取ReportTemplate模块失败: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("获取ReportTemplate模块失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 根据ReportModule状态获取包含该状态模块的ReportTemplate
     */
    @GetMapping("/by-module-status/{moduleStatus}")
    public ResponseEntity<List<ReportTemplate>> getTemplatesByModuleStatus(@PathVariable String moduleStatus) {
        List<ReportTemplate> templates = reportTemplateService.getTemplatesByModuleStatus(moduleStatus);
        return ResponseEntity.ok(templates);
    }

    /**
     * 获取活跃的ReportTemplate列表
     */
    @GetMapping("/active")
    public ResponseEntity<List<ReportTemplate>> getActiveTemplates() {
        List<ReportTemplate> templates = reportTemplateService.getActiveTemplates();
        return ResponseEntity.ok(templates);
    }
}
