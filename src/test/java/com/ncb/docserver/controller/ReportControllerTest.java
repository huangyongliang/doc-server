package com.ncb.docserver.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.ncb.docserver.entity.Report;
import com.ncb.docserver.entity.ReportTemplate;
import com.ncb.docserver.service.ReportService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.*;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * ReportController单元测试类
 */
@ExtendWith(MockitoExtension.class)
class ReportControllerTest {

    @Mock
    private ReportService reportService;

    @InjectMocks
    private ReportController reportController;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(reportController).build();
        objectMapper = new ObjectMapper();
        
        // 确保JavaTimeModule已注册
        if (!objectMapper.getRegisteredModuleIds().contains("com.fasterxml.jackson.datatype.jsr310.JavaTimeModule")) {
            objectMapper.registerModule(new JavaTimeModule());
        }
    }

    @Test
    void testCreateReport_Success() throws Exception {
        // 准备测试数据
        Report report = createTestReport();
        when(reportService.existsByReportId(anyString())).thenReturn(false);
        when(reportService.saveReport(any(Report.class))).thenReturn(report);

        // 执行测试
        mockMvc.perform(post("/api/reports")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(report)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reportId").value("TEST_REPORT_001"))
                .andExpect(jsonPath("$.name").value("测试报表"));

        // 验证服务调用
        verify(reportService).existsByReportId("TEST_REPORT_001");
        verify(reportService).saveReport(any(Report.class));
    }

    @Test
    void testCreateReport_ReportIdExists() throws Exception {
        // 准备测试数据
        Report report = createTestReport();
        when(reportService.existsByReportId(anyString())).thenReturn(true);

        // 执行测试
        mockMvc.perform(post("/api/reports")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(report)))
                .andExpect(status().isBadRequest());

        // 验证服务调用
        verify(reportService).existsByReportId("TEST_REPORT_001");
        verify(reportService, never()).saveReport(any(Report.class));
    }

    @Test
    void testGetAllReports_Success() throws Exception {
        // 准备测试数据
        List<Report> reports = Arrays.asList(createTestReport(), createTestReport2());
        when(reportService.findAllReports()).thenReturn(reports);

        // 执行测试
        mockMvc.perform(get("/api/reports"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].reportId").value("TEST_REPORT_001"))
                .andExpect(jsonPath("$[1].reportId").value("TEST_REPORT_002"));

        // 验证服务调用
        verify(reportService).findAllReports();
    }

    @Test
    void testGetReportById_Success() throws Exception {
        // 准备测试数据
        Report report = createTestReport();
        when(reportService.findById(1L)).thenReturn(Optional.of(report));

        // 执行测试
        mockMvc.perform(get("/api/reports/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reportId").value("TEST_REPORT_001"))
                .andExpect(jsonPath("$.name").value("测试报表"));

        // 验证服务调用
        verify(reportService).findById(1L);
    }

    @Test
    void testGetReportById_NotFound() throws Exception {
        // 准备测试数据
        when(reportService.findById(999L)).thenReturn(Optional.empty());

        // 执行测试
        mockMvc.perform(get("/api/reports/999"))
                .andExpect(status().isNotFound());

        // 验证服务调用
        verify(reportService).findById(999L);
    }

    @Test
    void testGetReportByReportId_Success() throws Exception {
        // 准备测试数据
        Report report = createTestReport();
        when(reportService.findByReportId("TEST_REPORT_001")).thenReturn(report);

        // 执行测试
        mockMvc.perform(get("/api/reports/report-id/TEST_REPORT_001"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reportId").value("TEST_REPORT_001"));

        // 验证服务调用
        verify(reportService).findByReportId("TEST_REPORT_001");
    }

    @Test
    void testGetReportByReportId_NotFound() throws Exception {
        // 准备测试数据
        when(reportService.findByReportId("NON_EXISTENT")).thenReturn(null);

        // 执行测试
        mockMvc.perform(get("/api/reports/report-id/NON_EXISTENT"))
                .andExpect(status().isNotFound());

        // 验证服务调用
        verify(reportService).findByReportId("NON_EXISTENT");
    }

    @Test
    void testSearchByName_Success() throws Exception {
        // 准备测试数据
        List<Report> reports = Arrays.asList(createTestReport());
        when(reportService.findByNameContaining("测试")).thenReturn(reports);

        // 执行测试
        mockMvc.perform(get("/api/reports/search/name")
                .param("name", "测试"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].name").value("测试报表"));

        // 验证服务调用
        verify(reportService).findByNameContaining("测试");
    }

    @Test
    void testGetReportsByStatus_Success() throws Exception {
        // 准备测试数据
        List<Report> reports = Arrays.asList(createTestReport());
        when(reportService.findByStatus("ACTIVE")).thenReturn(reports);

        // 执行测试
        mockMvc.perform(get("/api/reports/status/ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));

        // 验证服务调用
        verify(reportService).findByStatus("ACTIVE");
    }

    @Test
    void testGetActiveReports_Success() throws Exception {
        // 准备测试数据
        List<Report> reports = Arrays.asList(createTestReport());
        when(reportService.findActiveReports()).thenReturn(reports);

        // 执行测试
        mockMvc.perform(get("/api/reports/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].status").value("ACTIVE"));

        // 验证服务调用
        verify(reportService).findActiveReports();
    }

    @Test
    void testUpdateReport_Success() throws Exception {
        // 准备测试数据
        Report reportDetails = createTestReport();
        Report updatedReport = createTestReport();
        updatedReport.setName("更新后的报表");
        
        when(reportService.updateReport(eq(1L), any(Report.class))).thenReturn(updatedReport);

        // 执行测试
        mockMvc.perform(put("/api/reports/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(reportDetails)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("更新后的报表"));

        // 验证服务调用
        verify(reportService).updateReport(eq(1L), any(Report.class));
    }

    @Test
    void testUpdateReport_NotFound() throws Exception {
        // 准备测试数据
        Report reportDetails = createTestReport();
        when(reportService.updateReport(eq(999L), any(Report.class)))
                .thenThrow(new RuntimeException("报表不存在，ID: 999"));

        // 执行测试
        mockMvc.perform(put("/api/reports/999")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(reportDetails)))
                .andExpect(status().isNotFound());

        // 验证服务调用
        verify(reportService).updateReport(eq(999L), any(Report.class));
    }

    @Test
    void testDeleteReport_Success() throws Exception {
        // 准备测试数据
        Report report = createTestReport();
        when(reportService.findById(1L)).thenReturn(Optional.of(report));
        doNothing().when(reportService).deleteReport(1L);

        // 执行测试
        mockMvc.perform(delete("/api/reports/1"))
                .andExpect(status().isNoContent());

        // 验证服务调用
        verify(reportService).deleteReport(1L);
    }

    @Test
    void testDeleteReport_NotFound() throws Exception {
        // 准备测试数据
        when(reportService.findById(999L)).thenReturn(Optional.empty());

        // 执行测试
        mockMvc.perform(delete("/api/reports/999"))
                .andExpect(status().isNotFound());

        // 验证服务调用
        verify(reportService, never()).deleteReport(anyLong());
    }

    @Test
    void testCheckReportIdExists_True() throws Exception {
        // 准备测试数据
        when(reportService.existsByReportId("TEST_REPORT_001")).thenReturn(true);

        // 执行测试
        mockMvc.perform(get("/api/reports/exists/TEST_REPORT_001"))
                .andExpect(status().isOk())
                .andExpect(content().string("true"));

        // 验证服务调用
        verify(reportService).existsByReportId("TEST_REPORT_001");
    }

    @Test
    void testCheckReportIdExists_False() throws Exception {
        // 准备测试数据
        when(reportService.existsByReportId("NON_EXISTENT")).thenReturn(false);

        // 执行测试
        mockMvc.perform(get("/api/reports/exists/NON_EXISTENT"))
                .andExpect(status().isOk())
                .andExpect(content().string("false"));

        // 验证服务调用
        verify(reportService).existsByReportId("NON_EXISTENT");
    }

    @Test
    void testCountByStatus_Success() throws Exception {
        // 准备测试数据
        when(reportService.countByStatus("ACTIVE")).thenReturn(5L);

        // 执行测试
        mockMvc.perform(get("/api/reports/count/status/ACTIVE"))
                .andExpect(status().isOk())
                .andExpect(content().string("5"));

        // 验证服务调用
        verify(reportService).countByStatus("ACTIVE");
    }

    @Test
    void testGenerateReport_Success() throws Exception {
        // 准备测试数据
        Report generatedReport = createTestReport();
        when(reportService.generateReport(anyString(), anyString(), anyString(), anyMap(), anyMap()))
                .thenReturn(generatedReport);

        Map<String, Object> request = new HashMap<>();
        request.put("templateId", "TEMPLATE_001");
        request.put("reportName", "生成的报表");
        request.put("description", "自动生成的报表");
        request.put("keys", Map.of("key1", "value1"));
        request.put("getValues", Map.of("key1", "getValue1()"));

        // 执行测试
        mockMvc.perform(post("/api/reports/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.reportId").value("TEST_REPORT_001"));

        // 验证服务调用
        verify(reportService).generateReport(eq("TEMPLATE_001"), eq("生成的报表"), 
                eq("自动生成的报表"), anyMap(), anyMap());
    }

    @Test
    void testGenerateReport_MissingRequiredFields() throws Exception {
        // 准备测试数据 - 缺少必要字段
        Map<String, Object> request = new HashMap<>();
        request.put("description", "自动生成的报表");

        // 执行测试
        mockMvc.perform(post("/api/reports/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        // 验证服务调用
        verify(reportService, never()).generateReport(anyString(), anyString(), anyString(), anyMap(), anyMap());
    }

    // 辅助方法：创建测试报表
    private Report createTestReport() {
        Report report = new Report();
        report.setId(1L);
        report.setReportId("TEST_REPORT_001");
        report.setName("测试报表");
        report.setDescription("这是一个测试报表");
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

    // 辅助方法：创建第二个测试报表
    private Report createTestReport2() {
        Report report = new Report();
        report.setId(2L);
        report.setReportId("TEST_REPORT_002");
        report.setName("测试报表2");
        report.setDescription("这是第二个测试报表");
        report.setStatus("ACTIVE");
        report.setCreatedTime(LocalDateTime.now());
        report.setUpdatedTime(LocalDateTime.now());
        
        Map<String, String> keys = new HashMap<>();
        keys.put("reportDate", "2024-01-02");
        report.setKeys(keys);
        
        Map<String, String> getValues = new HashMap<>();
        getValues.put("reportDate", "getCurrentDate()");
        report.setGetValues(getValues);
        
        return report;
    }
}
