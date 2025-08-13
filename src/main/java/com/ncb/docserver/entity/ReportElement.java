package com.ncb.docserver.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.Map;

/**
 * 报表元素实体类 - 基础对象
 */
@Entity
@Table(name = "report_elements")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportElement {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 100)
    private String elementId;
    
    @Column(nullable = false, length = 50)
    private String type;
    
    @Column(columnDefinition = "TEXT")
    private String text; // 存储JS代码
    
    @ElementCollection
    @CollectionTable(name = "report_element_keys", 
                    joinColumns = @JoinColumn(name = "element_id"))
    @MapKeyColumn(name = "key_name")
    @Column(name = "key_value")
    private Map<String, String> keys; // 多个key，对应JS中的取值变量
    
    @ElementCollection
    @CollectionTable(name = "report_element_getvalues", 
                    joinColumns = @JoinColumn(name = "element_id"))
    @MapKeyColumn(name = "key_name")
    @Column(name = "getvalue_method")
    private Map<String, String> getValues; // key对应的取值方式
    
    @Column(length = 500)
    private String description;
    
    @Column(name = "created_time")
    private java.time.LocalDateTime createdTime;
    
    @Column(name = "updated_time")
    private java.time.LocalDateTime updatedTime;
    
    @PrePersist
    protected void onCreate() {
        createdTime = java.time.LocalDateTime.now();
        updatedTime = java.time.LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedTime = java.time.LocalDateTime.now();
    }
}
