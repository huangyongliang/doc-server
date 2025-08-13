package com.ncb.docserver.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.Map;

/**
 * 报表实体类 - 包含一个ReportTemplate和对应的key、getvalue
 */
@Entity
@Table(name = "reports")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Report {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 100)
    private String reportId;
    
    @Column(nullable = false, length = 200)
    private String name;
    
    @Column(length = 500)
    private String description;
    
    @ManyToOne(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinColumn(name = "template_id", nullable = false)
    @JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
    private ReportTemplate template; // 一个ReportTemplate
    
    // 用于接收前端传来的templateId
    @Transient
    @JsonProperty("templateId")
    private Long templateId;
    
    @ElementCollection
    @CollectionTable(name = "report_keys", 
                    joinColumns = @JoinColumn(name = "report_id"))
    @MapKeyColumn(name = "key_name")
    @Column(name = "key_value")
    private Map<String, String> keys; // 对应的key
    
    @ElementCollection
    @CollectionTable(name = "report_getvalues", 
                    joinColumns = @JoinColumn(name = "report_id"))
    @MapKeyColumn(name = "key_name")
    @Column(name = "getvalue_method")
    private Map<String, String> getValues; // key对应的取值方式
    
    @Column(length = 50)
    private String status;
    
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
