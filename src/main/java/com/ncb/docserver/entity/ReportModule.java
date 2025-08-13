package com.ncb.docserver.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.util.Set;

/**
 * 报表模块实体类 - 包含一个或多个ReportElement
 */
@Entity
@Table(name = "report_modules")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ReportModule {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false, length = 100)
    private String moduleId;
    
    @Column(nullable = false, length = 200)
    private String name;
    
    @Column(length = 500)
    private String description;
    
    @ManyToMany(fetch = FetchType.LAZY, cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @JoinTable(
        name = "module_elements",
        joinColumns = @JoinColumn(name = "module_id"),
        inverseJoinColumns = @JoinColumn(name = "element_id")
    )
    private Set<ReportElement> elements; // 一个或多个ReportElement
    
    @Column(name = "element_order")
    private Integer elementOrder; // 元素顺序
    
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
