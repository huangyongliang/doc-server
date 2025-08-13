package com.ncb.docserver.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.ncb.docserver.entity.Report;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Jackson配置测试类
 */
@SpringBootTest
@ActiveProfiles("test")
class JacksonConfigTest {

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testLocalDateTimeSerialization() throws Exception {
        // 创建测试报表
        Report report = new Report();
        report.setReportId("TEST_REPORT_001");
        report.setName("测试报表");
        report.setDescription("这是一个测试报表");
        report.setStatus("ACTIVE");
        
        LocalDateTime now = LocalDateTime.now();
        report.setCreatedTime(now);
        report.setUpdatedTime(now);
        
        // 设置keys和getValues
        Map<String, String> keys = new HashMap<>();
        keys.put("reportDate", "2024-01-01");
        keys.put("department", "技术部");
        report.setKeys(keys);
        
        Map<String, String> getValues = new HashMap<>();
        getValues.put("reportDate", "getCurrentDate()");
        getValues.put("department", "getCurrentDepartment()");
        report.setGetValues(getValues);

        // 序列化
        String json = objectMapper.writeValueAsString(report);
        assertNotNull(json);
        assertTrue(json.contains("TEST_REPORT_001"));
        assertTrue(json.contains("测试报表"));
        
        // 验证时间字段被正确序列化
        assertTrue(json.contains("createdTime"));
        assertTrue(json.contains("updatedTime"));
        
        System.out.println("序列化结果: " + json);
    }

    @Test
    void testLocalDateTimeDeserialization() throws Exception {
        // 准备JSON字符串
        String json = "{\"reportId\":\"TEST_REPORT_002\",\"name\":\"反序列化测试报表\",\"description\":\"测试反序列化功能\",\"status\":\"ACTIVE\",\"createdTime\":\"2024-01-01 10:00:00\",\"updatedTime\":\"2024-01-01 10:00:00\"}";

        // 反序列化
        Report report = objectMapper.readValue(json, Report.class);
        
        // 验证结果
        assertNotNull(report);
        assertEquals("TEST_REPORT_002", report.getReportId());
        assertEquals("反序列化测试报表", report.getName());
        assertEquals("测试反序列化功能", report.getDescription());
        assertEquals("ACTIVE", report.getStatus());
        
        // 验证时间字段
        assertNotNull(report.getCreatedTime());
        assertNotNull(report.getUpdatedTime());
        assertEquals(2024, report.getCreatedTime().getYear());
        assertEquals(1, report.getCreatedTime().getMonthValue());
        assertEquals(1, report.getCreatedTime().getDayOfMonth());
        assertEquals(10, report.getCreatedTime().getHour());
        assertEquals(0, report.getCreatedTime().getMinute());
        
        System.out.println("反序列化结果: " + report);
    }

    @Test
    void testObjectMapperConfiguration() {
        // 验证ObjectMapper是否正确配置
        assertNotNull(objectMapper);
        
        // 验证是否包含JavaTimeModule
        assertTrue(objectMapper.getRegisteredModuleIds().contains("com.fasterxml.jackson.datatype.jsr310.JavaTimeModule"));
    }
}
