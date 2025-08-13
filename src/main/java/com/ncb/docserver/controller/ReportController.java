package com.ncb.docserver.controller;

import com.ncb.docserver.entity.Report;
import com.ncb.docserver.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

/**
 * 报表控制器
 */
@RestController
@RequestMapping("/api/reports")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ReportController {
    
    private final ReportService reportService;
    
    /**
     * 创建新报表
     */
    @PostMapping
    public ResponseEntity<Report> createReport(@RequestBody Report report) {
        try {
            // 检查报表ID是否已存在
            if (reportService.existsByReportId(report.getReportId())) {
                return ResponseEntity.badRequest().build();
            }
            
            Report savedReport = reportService.saveReport(report);
            log.info("创建报表成功: {}", savedReport.getReportId());
            return new ResponseEntity<>(savedReport, HttpStatus.CREATED);
        } catch (Exception e) {
            log.error("创建报表失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 获取所有报表
     */
    @GetMapping
    public ResponseEntity<List<Report>> getAllReports() {
        try {
            List<Report> reports = reportService.findAllReports();
            return ResponseEntity.ok(reports);
        } catch (Exception e) {
            log.error("获取所有报表失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 根据ID获取报表
     */
    @GetMapping("/{id}")
    public ResponseEntity<Report> getReportById(@PathVariable Long id) {
        try {
            return reportService.findById(id)
                    .map(report -> ResponseEntity.ok(report))
                    .orElse(ResponseEntity.notFound().build());
        } catch (Exception e) {
            log.error("获取报表失败，ID: {}, 错误: {}", id, e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 根据报表ID获取报表
     */
    @GetMapping("/report-id/{reportId}")
    public ResponseEntity<Report> getReportByReportId(@PathVariable String reportId) {
        try {
            Report report = reportService.findByReportId(reportId);
            if (report != null) {
                return ResponseEntity.ok(report);
            } else {
                return ResponseEntity.notFound().build();
            }
        } catch (Exception e) {
            log.error("根据报表ID获取报表失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 根据名称搜索报表
     */
    @GetMapping("/search/name")
    public ResponseEntity<List<Report>> searchByName(@RequestParam String name) {
        try {
            List<Report> reports = reportService.findByNameContaining(name);
            return ResponseEntity.ok(reports);
        } catch (Exception e) {
            log.error("根据名称搜索报表失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 根据状态查找报表
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Report>> getReportsByStatus(@PathVariable String status) {
        try {
            List<Report> reports = reportService.findByStatus(status);
            return ResponseEntity.ok(reports);
        } catch (Exception e) {
            log.error("根据状态查找报表失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 根据模板ID查找报表
     */
    @GetMapping("/template/{templateId}")
    public ResponseEntity<List<Report>> getReportsByTemplateId(@PathVariable String templateId) {
        try {
            List<Report> reports = reportService.findByTemplateId(templateId);
            return ResponseEntity.ok(reports);
        } catch (Exception e) {
            log.error("根据模板ID查找报表失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 根据模板名称查找报表
     */
    @GetMapping("/template-name")
    public ResponseEntity<List<Report>> getReportsByTemplateName(@RequestParam String templateName) {
        try {
            List<Report> reports = reportService.findByTemplateNameContaining(templateName);
            return ResponseEntity.ok(reports);
        } catch (Exception e) {
            log.error("根据模板名称查找报表失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 根据状态和名称查找报表
     */
    @GetMapping("/search/status-name")
    public ResponseEntity<List<Report>> searchByStatusAndName(
            @RequestParam String status, @RequestParam String name) {
        try {
            List<Report> reports = reportService.findByStatusAndNameContaining(status, name);
            return ResponseEntity.ok(reports);
        } catch (Exception e) {
            log.error("根据状态和名称查找报表失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 获取所有活跃的报表
     */
    @GetMapping("/active")
    public ResponseEntity<List<Report>> getActiveReports() {
        try {
            List<Report> reports = reportService.findActiveReports();
            return ResponseEntity.ok(reports);
        } catch (Exception e) {
            log.error("获取活跃报表失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 根据创建时间范围查找报表
     */
    @GetMapping("/search/date-range")
    public ResponseEntity<List<Report>> searchByDateRange(
            @RequestParam String startTime, @RequestParam String endTime) {
        try {
            java.time.LocalDateTime start = java.time.LocalDateTime.parse(startTime);
            java.time.LocalDateTime end = java.time.LocalDateTime.parse(endTime);
            List<Report> reports = reportService.findByCreatedTimeBetween(start, end);
            return ResponseEntity.ok(reports);
        } catch (Exception e) {
            log.error("根据时间范围查找报表失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 更新报表
     */
    @PutMapping("/{id}")
    public ResponseEntity<Report> updateReport(@PathVariable Long id, @RequestBody Report reportDetails) {
        try {
            Report updatedReport = reportService.updateReport(id, reportDetails);
            log.info("更新报表成功: {}", updatedReport.getReportId());
            return ResponseEntity.ok(updatedReport);
        } catch (RuntimeException e) {
            log.error("更新报表失败: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("更新报表失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 删除报表
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReport(@PathVariable Long id) {
        try {
            reportService.deleteReport(id);
            log.info("删除报表成功，ID: {}", id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.error("删除报表失败: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("删除报表失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 检查报表ID是否已存在
     */
    @GetMapping("/exists/{reportId}")
    public ResponseEntity<Boolean> checkReportIdExists(@PathVariable String reportId) {
        try {
            boolean exists = reportService.existsByReportId(reportId);
            return ResponseEntity.ok(exists);
        } catch (Exception e) {
            log.error("检查报表ID是否存在失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 根据状态统计数量
     */
    @GetMapping("/count/status/{status}")
    public ResponseEntity<Long> countByStatus(@PathVariable String status) {
        try {
            long count = reportService.countByStatus(status);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            log.error("统计状态数量失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 根据模板ID统计数量
     */
    @GetMapping("/count/template/{templateId}")
    public ResponseEntity<Long> countByTemplateId(@PathVariable String templateId) {
        try {
            long count = reportService.countByTemplateId(templateId);
            return ResponseEntity.ok(count);
        } catch (Exception e) {
            log.error("统计模板数量失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * 生成报表（基于模板和参数）
     */
    @PostMapping("/generate")
    public ResponseEntity<Report> generateReport(@RequestBody Map<String, Object> request) {
        try {
            String templateId = (String) request.get("templateId");
            String reportName = (String) request.get("reportName");
            String description = (String) request.get("description");
            @SuppressWarnings("unchecked")
            Map<String, String> keys = (Map<String, String>) request.get("keys");
            @SuppressWarnings("unchecked")
            Map<String, String> getValues = (Map<String, String>) request.get("getValues");
            
            if (templateId == null || reportName == null) {
                return ResponseEntity.badRequest().build();
            }
            
            Report generatedReport = reportService.generateReport(templateId, reportName, description, keys, getValues);
            log.info("生成报表成功: {}", generatedReport.getReportId());
            return new ResponseEntity<>(generatedReport, HttpStatus.CREATED);
        } catch (RuntimeException e) {
            log.error("生成报表失败: {}", e.getMessage());
            return ResponseEntity.badRequest().build();
        } catch (Exception e) {
            log.error("生成报表失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
