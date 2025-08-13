package com.ncb.docserver.service;

import com.ncb.docserver.entity.ReportElement;
import com.ncb.docserver.repository.ReportElementRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * ReportElement服务类
 * 提供ReportElement的业务逻辑
 */
@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ReportElementService {

    private final ReportElementRepository reportElementRepository;

    /**
     * 创建ReportElement
     */
    public ReportElement createReportElement(ReportElement reportElement) {
        if (reportElement.getCreatedTime() == null) {
            reportElement.setCreatedTime(LocalDateTime.now());
        }
        if (reportElement.getUpdatedTime() == null) {
            reportElement.setUpdatedTime(LocalDateTime.now());
        }

        
        ReportElement savedElement = reportElementRepository.save(reportElement);
        log.info("创建ReportElement成功: {}", savedElement.getElementId());
        return savedElement;
    }

    /**
     * 根据ID获取ReportElement
     */
    @Transactional(readOnly = true)
    public Optional<ReportElement> getReportElementById(Long id) {
        return reportElementRepository.findById(id);
    }

    /**
     * 根据elementId获取ReportElement
     */
    @Transactional(readOnly = true)
    public ReportElement getReportElementByElementId(String elementId) {
        return reportElementRepository.findByElementId(elementId);
    }

    /**
     * 获取所有ReportElement
     */
    @Transactional(readOnly = true)
    public List<ReportElement> getAllReportElements() {
        return reportElementRepository.findAll();
    }

    /**
     * 根据类型获取ReportElement列表
     */
    @Transactional(readOnly = true)
    public List<ReportElement> getReportElementsByType(String type) {
        return reportElementRepository.findByType(type);
    }

    /**
     * 根据描述搜索ReportElement
     */
    @Transactional(readOnly = true)
    public List<ReportElement> searchReportElementsByDescription(String description) {
        return reportElementRepository.findByDescriptionContaining(description);
    }

    /**
     * 更新ReportElement
     */
    public ReportElement updateReportElement(Long id, ReportElement updateData) {
        Optional<ReportElement> existingElement = reportElementRepository.findById(id);
        if (existingElement.isPresent()) {
            ReportElement element = existingElement.get();
            
            // 更新字段
            if (updateData.getType() != null) {
                element.setType(updateData.getType());
            }
            if (updateData.getText() != null) {
                element.setText(updateData.getText());
            }
            if (updateData.getDescription() != null) {
                element.setDescription(updateData.getDescription());
            }
            if (updateData.getKeys() != null) {
                element.setKeys(updateData.getKeys());
            }
            if (updateData.getGetValues() != null) {
                element.setGetValues(updateData.getGetValues());
            }

            
            element.setUpdatedTime(LocalDateTime.now());
            
            ReportElement updatedElement = reportElementRepository.save(element);
            log.info("更新ReportElement成功: {}", updatedElement.getElementId());
            return updatedElement;
        } else {
            throw new RuntimeException("ReportElement不存在: " + id);
        }
    }

    /**
     * 删除ReportElement
     */
    public void deleteReportElement(Long id) {
        if (reportElementRepository.existsById(id)) {
            reportElementRepository.deleteById(id);
            log.info("删除ReportElement成功: {}", id);
        } else {
            throw new RuntimeException("ReportElement不存在: " + id);
        }
    }

    /**
     * 检查elementId是否存在
     */
    @Transactional(readOnly = true)
    public boolean existsByElementId(String elementId) {
        return reportElementRepository.existsByElementId(elementId);
    }


}
