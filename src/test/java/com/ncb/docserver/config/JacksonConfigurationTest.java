package com.ncb.docserver.config;

import com.fasterxml.jackson.databind.ObjectMapper;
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
class JacksonConfigurationTest {

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testObjectMapperConfiguration() {
        assertNotNull(objectMapper);
        
        // 验证是否包含JavaTimeModule
        assertTrue(objectMapper.getRegisteredModuleIds().contains("com.fasterxml.jackson.datatype.jsr310.JavaTimeModule"));
        
        System.out.println("ObjectMapper配置正确，已注册模块: " + objectMapper.getRegisteredModuleIds());
    }

    @Test
    void testLocalDateTimeSerialization() throws Exception {
        // 创建测试数据
        Map<String, Object> testData = new HashMap<>();
        testData.put("timestamp", LocalDateTime.now());
        testData.put("name", "测试数据");
        
        // 序列化
        String json = objectMapper.writeValueAsString(testData);
        assertNotNull(json);
        assertTrue(json.contains("timestamp"));
        assertTrue(json.contains("测试数据"));
        
        System.out.println("序列化结果: " + json);
    }
}
