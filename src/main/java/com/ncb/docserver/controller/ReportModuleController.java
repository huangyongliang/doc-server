package com.ncb.docserver.controller;

import com.ncb.docserver.entity.ReportModule;
import com.ncb.docserver.entity.ReportElement;
import com.ncb.docserver.service.ReportModuleService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * ReportModule控制器
 * 提供ReportModule的REST API
 */
@RestController
@RequestMapping("/api/report-modules")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ReportModuleController {

    private final ReportModuleService reportModuleService;

    /**
     * 创建ReportModule
     */
    @PostMapping
    public ResponseEntity<ReportModule> createReportModule(@RequestBody ReportModule reportModule) {
        try {
            ReportModule createdModule = reportModuleService.createReportModule(reportModule);
            log.info("创建ReportModule成功: {}", createdModule.getModuleId());
            return new ResponseEntity<>(createdModule, HttpStatus.CREATED);
        } catch (Exception e) {
            log.error("创建ReportModule失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * 根据ID获取ReportModule
     */
    @GetMapping("/{id}")
    public ResponseEntity<ReportModule> getReportModuleById(@PathVariable Long id) {
        Optional<ReportModule> module = reportModuleService.getReportModuleById(id);
        if (module.isPresent()) {
            return ResponseEntity.ok(module.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 根据moduleId获取ReportModule
     */
    @GetMapping("/module-id/{moduleId}")
    public ResponseEntity<ReportModule> getReportModuleByModuleId(@PathVariable String moduleId) {
        ReportModule module = reportModuleService.getReportModuleByModuleId(moduleId);
        if (module != null) {
            return ResponseEntity.ok(module);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 获取所有ReportModule
     */
    @GetMapping
    public ResponseEntity<List<ReportModule>> getAllReportModules() {
        List<ReportModule> modules = reportModuleService.getAllReportModules();
        return ResponseEntity.ok(modules);
    }

    /**
     * 根据状态获取ReportModule列表
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<ReportModule>> getReportModulesByStatus(@PathVariable String status) {
        List<ReportModule> modules = reportModuleService.getReportModulesByStatus(status);
        return ResponseEntity.ok(modules);
    }

    /**
     * 根据描述搜索ReportModule
     */
    @GetMapping("/search/description")
    public ResponseEntity<List<ReportModule>> searchReportModulesByDescription(@RequestParam String description) {
        List<ReportModule> modules = reportModuleService.searchReportModulesByDescription(description);
        return ResponseEntity.ok(modules);
    }

    /**
     * 更新ReportModule
     */
    @PutMapping("/{id}")
    public ResponseEntity<ReportModule> updateReportModule(@PathVariable Long id, @RequestBody ReportModule updateData) {
        try {
            ReportModule updatedModule = reportModuleService.updateReportModule(id, updateData);
            log.info("更新ReportModule成功: {}", updatedModule.getModuleId());
            return ResponseEntity.ok(updatedModule);
        } catch (RuntimeException e) {
            log.error("更新ReportModule失败: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("更新ReportModule失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 删除ReportModule
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReportModule(@PathVariable Long id) {
        try {
            reportModuleService.deleteReportModule(id);
            log.info("删除ReportModule成功: {}", id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.error("删除ReportModule失败: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("删除ReportModule失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 检查moduleId是否存在
     */
    @GetMapping("/exists/{moduleId}")
    public ResponseEntity<String> checkModuleIdExists(@PathVariable String moduleId) {
        boolean exists = reportModuleService.existsByModuleId(moduleId);
        return ResponseEntity.ok(String.valueOf(exists));
    }

    /**
     * 统计指定状态的ReportModule数量
     */
    @GetMapping("/count/status/{status}")
    public ResponseEntity<String> countByStatus(@PathVariable String status) {
        long count = reportModuleService.countByStatus(status);
        return ResponseEntity.ok(String.valueOf(count));
    }

    /**
     * 添加ReportElement到ReportModule
     */
    @PostMapping("/{moduleId}/elements/{elementId}")
    public ResponseEntity<ReportModule> addElementToModule(@PathVariable Long moduleId, @PathVariable Long elementId) {
        try {
            ReportModule updatedModule = reportModuleService.addElementToModule(moduleId, elementId);
            log.info("添加ReportElement到ReportModule成功: moduleId={}, elementId={}", moduleId, elementId);
            return ResponseEntity.ok(updatedModule);
        } catch (RuntimeException e) {
            log.error("添加ReportElement到ReportModule失败: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("添加ReportElement到ReportModule失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 从ReportModule移除ReportElement
     */
    @DeleteMapping("/{moduleId}/elements/{elementId}")
    public ResponseEntity<ReportModule> removeElementFromModule(@PathVariable Long moduleId, @PathVariable Long elementId) {
        try {
            ReportModule updatedModule = reportModuleService.removeElementFromModule(moduleId, elementId);
            log.info("从ReportModule移除ReportElement成功: moduleId={}, elementId={}", moduleId, elementId);
            return ResponseEntity.ok(updatedModule);
        } catch (RuntimeException e) {
            log.error("从ReportModule移除ReportElement失败: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("从ReportModule移除ReportElement失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 获取ReportModule包含的所有ReportElement
     */
    @GetMapping("/{moduleId}/elements")
    public ResponseEntity<Set<ReportElement>> getModuleElements(@PathVariable Long moduleId) {
        try {
            Set<ReportElement> elements = reportModuleService.getModuleElements(moduleId);
            return ResponseEntity.ok(elements);
        } catch (RuntimeException e) {
            log.error("获取ReportModule元素失败: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("获取ReportModule元素失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 根据ReportElement类型获取包含该类型元素的ReportModule
     */
    @GetMapping("/by-element-type/{elementType}")
    public ResponseEntity<List<ReportModule>> getModulesByElementType(@PathVariable String elementType) {
        try {
            List<ReportModule> modules = reportModuleService.getModulesByElementType(elementType);
            return ResponseEntity.ok(modules);
        } catch (Exception e) {
            log.error("根据元素类型获取ReportModule失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
