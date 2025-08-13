package com.ncb.docserver.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.ncb.docserver.entity.Report;
import com.ncb.docserver.entity.ReportTemplate;
import com.ncb.docserver.repository.ReportRepository;
import com.ncb.docserver.repository.ReportTemplateRepository;
import com.ncb.docserver.service.ReportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureTestDatabase;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * ReportController集成测试类
 */
@SpringBootTest
// @AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.ANY)
@ActiveProfiles("test")
@Transactional
class ReportControllerIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ReportRepository reportRepository;

    @Autowired
    private ReportTemplateRepository reportTemplateRepository;

    @Autowired
    private ReportService reportService;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
        objectMapper = new ObjectMapper();
        
        // 确保JavaTimeModule已注册
        if (!objectMapper.getRegisteredModuleIds().contains("com.fasterxml.jackson.datatype.jsr310.JavaTimeModule")) {
            objectMapper.registerModule(new JavaTimeModule());
        }
    }

    @Test
    void testCreateAndRetrieveReport() throws Exception {
        // 创建测试模板
        ReportTemplate template = createTestTemplate();
        ReportTemplate savedTemplate = reportTemplateRepository.save(template);

        // 创建测试报表
        Report report = createTestReport(savedTemplate);

        // 测试创建报表
        mockMvc.perform(post("/api/reports")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(report)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reportId").value("TEST_REPORT_001"))
                .andExpect(jsonPath("$.name").value("测试报表"));

        // 测试获取所有报表
        mockMvc.perform(get("/api/reports"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].reportId").value("TEST_REPORT_001"));

        // 测试根据ID获取报表
        mockMvc.perform(get("/api/reports/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reportId").value("TEST_REPORT_001"));
    }

    @Test
    void testUpdateReport() throws Exception {
        // 创建测试模板和报表
        ReportTemplate template = createTestTemplate();
        ReportTemplate savedTemplate = reportTemplateRepository.save(template);
        Report report = createTestReport(savedTemplate);
        Report savedReport = reportRepository.save(report);

        // 更新报表
        Report updateData = createTestReport(savedTemplate);
        updateData.setName("更新后的报表名称");

        mockMvc.perform(put("/api/reports/" + savedReport.getId())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(updateData)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("更新后的报表名称"));
    }

    @Test
    void testDeleteReport() throws Exception {
        // 创建测试模板和报表
        ReportTemplate template = createTestTemplate();
        ReportTemplate savedTemplate = reportTemplateRepository.save(template);
        Report report = createTestReport(savedTemplate);
        Report savedReport = reportRepository.save(report);

        // 测试删除报表
        mockMvc.perform(delete("/api/reports/" + savedReport.getId()))
                .andExpect(status().isNoContent());

        // 验证报表已被删除
        mockMvc.perform(get("/api/reports/" + savedReport.getId()))
                .andExpect(status().isNotFound());
    }

    @Test
    void testSearchReports() throws Exception {
        // 创建测试模板和报表
        ReportTemplate template = createTestTemplate();
        ReportTemplate savedTemplate = reportTemplateRepository.save(template);
        Report report = createTestReport(savedTemplate);
        reportRepository.save(report);

        // 测试按名称搜索
        mockMvc.perform(get("/api/reports/search/name")
                .param("name", "测试"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].name").value("测试报表"));

        // 测试按状态搜索
        mockMvc.perform(get("/api/reports/status/ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));
    }

    @Test
    void testGenerateReport() throws Exception {
        // 创建测试模板
        ReportTemplate template = createTestTemplate();
        ReportTemplate savedTemplate = reportTemplateRepository.save(template);

        // 准备生成报表的请求
        Map<String, Object> request = new HashMap<>();
        request.put("templateId", savedTemplate.getTemplateId());
        request.put("reportName", "自动生成的报表");
        request.put("description", "通过API自动生成的报表");
        request.put("keys", Map.of("key1", "value1", "key2", "value2"));
        request.put("getValues", Map.of("key1", "getValue1()", "key2", "getValue2()"));

        // 测试生成报表
        mockMvc.perform(post("/api/reports/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("自动生成的报表"))
                .andExpect(jsonPath("$.template.templateId").value(savedTemplate.getTemplateId()));
    }

    @Test
    void testGenerateReportWithInvalidTemplate() throws Exception {
        // 准备生成报表的请求（使用不存在的模板ID）
        Map<String, Object> request = new HashMap<>();
        request.put("templateId", "NON_EXISTENT_TEMPLATE");
        request.put("reportName", "自动生成的报表");
        request.put("description", "通过API自动生成的报表");

        // 测试生成报表失败
        mockMvc.perform(post("/api/reports/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGenerateReportWithMissingFields() throws Exception {
        // 准备生成报表的请求（缺少必要字段）
        Map<String, Object> request = new HashMap<>();
        request.put("description", "通过API自动生成的报表");

        // 测试生成报表失败
        mockMvc.perform(post("/api/reports/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testCheckReportIdExists() throws Exception {
        // 创建测试模板和报表
        ReportTemplate template = createTestTemplate();
        ReportTemplate savedTemplate = reportTemplateRepository.save(template);
        Report report = createTestReport(savedTemplate);
        reportRepository.save(report);

        // 测试检查存在的报表ID
        mockMvc.perform(get("/api/reports/exists/TEST_REPORT_001"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        // 测试检查不存在的报表ID
        mockMvc.perform(get("/api/reports/exists/NON_EXISTENT"))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));
    }

    @Test
    void testCountReports() throws Exception {
        // 创建测试模板和报表
        ReportTemplate template = createTestTemplate();
        ReportTemplate savedTemplate = reportTemplateRepository.save(template);
        Report report = createTestReport(savedTemplate);
        reportRepository.save(report);

        // 测试按状态统计
        mockMvc.perform(get("/api/reports/count/status/ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(content().string("1"));

        // 测试按模板统计
        mockMvc.perform(get("/api/reports/count/template/" + savedTemplate.getTemplateId()))
                .andExpect(status().isOk())
                .andExpect(content().string("1"));
    }

    // 辅助方法：创建测试模板
    private ReportTemplate createTestTemplate() {
        ReportTemplate template = new ReportTemplate();
        template.setTemplateId("TEST_TEMPLATE_001");
        template.setName("测试模板");
        template.setDescription("这是一个测试模板");
        template.setVersion("1.0");
        template.setStatus("ACTIVE");
        template.setCreatedTime(LocalDateTime.now());
        template.setUpdatedTime(LocalDateTime.now());
        return template;
    }

    // 辅助方法：创建测试报表
    private Report createTestReport(ReportTemplate template) {
        Report report = new Report();
        report.setReportId("TEST_REPORT_001");
        report.setName("测试报表");
        report.setDescription("这是一个测试报表");
        report.setTemplate(template);
        report.setStatus("ACTIVE");
        report.setCreatedTime(LocalDateTime.now());
        report.setUpdatedTime(LocalDateTime.now());

        // 设置keys和getValues
        Map<String, String> keys = new HashMap<>();
        keys.put("reportDate", "2024-01-01");
        keys.put("department", "技术部");
        report.setKeys(keys);

        Map<String, String> getValues = new HashMap<>();
        getValues.put("reportDate", "getCurrentDate()");
        getValues.put("department", "getCurrentDepartment()");
        report.setGetValues(getValues);

        return report;
    }
}
