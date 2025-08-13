package com.ncb.docserver.service;

import com.ncb.docserver.entity.Report;
import com.ncb.docserver.entity.ReportTemplate;
import com.ncb.docserver.repository.ReportRepository;
import com.ncb.docserver.repository.ReportTemplateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;

/**
 * 报表服务类
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ReportService {
    
    private final ReportRepository reportRepository;
    private final ReportTemplateRepository reportTemplateRepository;
    
    /**
     * 保存报表
     */
    public Report saveReport(Report report) {
        log.info("保存报表: {}", report.getReportId());
        
        // 如果传入了templateId，需要先查找对应的ReportTemplate
        if (report.getTemplateId() != null) {
            Optional<ReportTemplate> template = reportTemplateRepository.findById(report.getTemplateId());
            if (template.isPresent()) {
                report.setTemplate(template.get());
            } else {
                throw new IllegalArgumentException("模板ID不存在: " + report.getTemplateId());
            }
        }
        
        // 验证模板是否存在
        if (report.getTemplate() == null) {
            throw new IllegalArgumentException("模板不能为空");
        }
        
        return reportRepository.save(report);
    }
    
    /**
     * 根据ID查找报表
     */
    @Transactional(readOnly = true)
    public Optional<Report> findById(Long id) {
        return reportRepository.findById(id);
    }
    
    /**
     * 根据报表ID查找
     */
    @Transactional(readOnly = true)
    public Report findByReportId(String reportId) {
        return reportRepository.findByReportId(reportId);
    }
    
    /**
     * 查找所有报表
     */
    @Transactional(readOnly = true)
    public List<Report> findAllReports() {
        return reportRepository.findAll();
    }
    
    /**
     * 根据名称查找报表
     */
    @Transactional(readOnly = true)
    public List<Report> findByNameContaining(String name) {
        return reportRepository.findByNameContaining(name);
    }
    
    /**
     * 根据状态查找报表
     */
    @Transactional(readOnly = true)
    public List<Report> findByStatus(String status) {
        return reportRepository.findByStatus(status);
    }
    
    /**
     * 根据模板ID查找报表
     */
    @Transactional(readOnly = true)
    public List<Report> findByTemplateId(String templateId) {
        return reportRepository.findByTemplateId(templateId);
    }
    
    /**
     * 根据模板名称查找报表
     */
    @Transactional(readOnly = true)
    public List<Report> findByTemplateNameContaining(String templateName) {
        return reportRepository.findByTemplateNameContaining(templateName);
    }
    
    /**
     * 根据状态和名称查找报表
     */
    @Transactional(readOnly = true)
    public List<Report> findByStatusAndNameContaining(String status, String name) {
        return reportRepository.findByStatusAndNameContaining(status, name);
    }
    
    /**
     * 查找所有活跃的报表
     */
    @Transactional(readOnly = true)
    public List<Report> findActiveReports() {
        return reportRepository.findActiveReports();
    }
    
    /**
     * 根据创建时间范围查找报表
     */
    @Transactional(readOnly = true)
    public List<Report> findByCreatedTimeBetween(java.time.LocalDateTime startTime, java.time.LocalDateTime endTime) {
        return reportRepository.findByCreatedTimeBetween(startTime, endTime);
    }
    
    /**
     * 更新报表
     */
    public Report updateReport(Long id, Report reportDetails) {
        Optional<Report> existingReport = reportRepository.findById(id);
        if (existingReport.isPresent()) {
            Report report = existingReport.get();
            report.setReportId(reportDetails.getReportId());
            report.setName(reportDetails.getName());
            report.setDescription(reportDetails.getDescription());
            report.setTemplate(reportDetails.getTemplate());
            report.setKeys(reportDetails.getKeys());
            report.setGetValues(reportDetails.getGetValues());
            report.setStatus(reportDetails.getStatus());
            log.info("更新报表成功: {}", report.getReportId());
            return reportRepository.save(report);
        } else {
            throw new RuntimeException("报表不存在，ID: " + id);
        }
    }
    
    /**
     * 删除报表
     */
    public void deleteReport(Long id) {
        Optional<Report> report = reportRepository.findById(id);
        if (report.isPresent()) {
            log.info("删除报表成功: {}", report.get().getReportId());
            reportRepository.deleteById(id);
        } else {
            throw new RuntimeException("报表不存在，ID: " + id);
        }
    }
    
    /**
     * 根据报表ID检查是否存在
     */
    @Transactional(readOnly = true)
    public boolean existsByReportId(String reportId) {
        return reportRepository.findByReportId(reportId) != null;
    }
    
    /**
     * 根据状态统计数量
     */
    @Transactional(readOnly = true)
    public long countByStatus(String status) {
        return reportRepository.findByStatus(status).size();
    }
    
    /**
     * 根据模板ID统计数量
     */
    @Transactional(readOnly = true)
    public long countByTemplateId(String templateId) {
        return reportRepository.findByTemplateId(templateId).size();
    }
    
    /**
     * 生成报表（基于模板和参数）
     */
    public Report generateReport(String templateId, String reportName, String description, 
                               java.util.Map<String, String> keys, java.util.Map<String, String> getValues) {
        // 查找模板
        ReportTemplate template = reportTemplateRepository.findByTemplateId(templateId);
        if (template == null) {
            throw new RuntimeException("模板不存在: " + templateId);
        }
        
        // 创建新报表
        Report report = new Report();
        report.setReportId(generateReportId());
        report.setName(reportName);
        report.setDescription(description);
        report.setTemplate(template);
        report.setKeys(keys);
        report.setGetValues(getValues);
        report.setStatus("ACTIVE");
        
        log.info("生成报表成功: {}", report.getReportId());
        return reportRepository.save(report);
    }
    
    /**
     * 生成唯一的报表ID
     */
    private String generateReportId() {
        String prefix = "REPORT_";
        long timestamp = System.currentTimeMillis();
        return prefix + timestamp;
    }
}
