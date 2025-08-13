package com.ncb.docserver.controller;

import com.ncb.docserver.entity.ReportElement;
import com.ncb.docserver.service.ReportElementService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

/**
 * ReportElement控制器
 * 提供ReportElement的REST API
 */
@RestController
@RequestMapping("/api/report-elements")
@RequiredArgsConstructor
@Slf4j
@CrossOrigin(origins = "*")
public class ReportElementController {

    private final ReportElementService reportElementService;

    /**
     * 创建ReportElement
     */
    @PostMapping
    public ResponseEntity<ReportElement> createReportElement(@RequestBody ReportElement reportElement) {
        try {
            ReportElement createdElement = reportElementService.createReportElement(reportElement);
            log.info("创建ReportElement成功: {}", createdElement.getElementId());
            return new ResponseEntity<>(createdElement, HttpStatus.CREATED);
        } catch (Exception e) {
            log.error("创建ReportElement失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.BAD_REQUEST);
        }
    }

    /**
     * 根据ID获取ReportElement
     */
    @GetMapping("/{id}")
    public ResponseEntity<ReportElement> getReportElementById(@PathVariable Long id) {
        Optional<ReportElement> element = reportElementService.getReportElementById(id);
        if (element.isPresent()) {
            return ResponseEntity.ok(element.get());
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 根据elementId获取ReportElement
     */
    @GetMapping("/element-id/{elementId}")
    public ResponseEntity<ReportElement> getReportElementByElementId(@PathVariable String elementId) {
        ReportElement element = reportElementService.getReportElementByElementId(elementId);
        if (element != null) {
            return ResponseEntity.ok(element);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    /**
     * 获取所有ReportElement
     */
    @GetMapping
    public ResponseEntity<List<ReportElement>> getAllReportElements() {
        List<ReportElement> elements = reportElementService.getAllReportElements();
        return ResponseEntity.ok(elements);
    }

    /**
     * 根据类型获取ReportElement列表
     */
    @GetMapping("/type/{type}")
    public ResponseEntity<List<ReportElement>> getReportElementsByType(@PathVariable String type) {
        List<ReportElement> elements = reportElementService.getReportElementsByType(type);
        return ResponseEntity.ok(elements);
    }

    /**
     * 根据描述搜索ReportElement
     */
    @GetMapping("/search/description")
    public ResponseEntity<List<ReportElement>> searchReportElementsByDescription(@RequestParam String description) {
        List<ReportElement> elements = reportElementService.searchReportElementsByDescription(description);
        return ResponseEntity.ok(elements);
    }

    /**
     * 更新ReportElement
     */
    @PutMapping("/{id}")
    public ResponseEntity<ReportElement> updateReportElement(@PathVariable Long id, @RequestBody ReportElement updateData) {
        try {
            ReportElement updatedElement = reportElementService.updateReportElement(id, updateData);
            log.info("更新ReportElement成功: {}", updatedElement.getElementId());
            return ResponseEntity.ok(updatedElement);
        } catch (RuntimeException e) {
            log.error("更新ReportElement失败: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("更新ReportElement失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 删除ReportElement
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteReportElement(@PathVariable Long id) {
        try {
            reportElementService.deleteReportElement(id);
            log.info("删除ReportElement成功: {}", id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            log.error("删除ReportElement失败: {}", e.getMessage());
            return ResponseEntity.notFound().build();
        } catch (Exception e) {
            log.error("删除ReportElement失败: {}", e.getMessage());
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    /**
     * 检查elementId是否存在
     */
    @GetMapping("/exists/{elementId}")
    public ResponseEntity<String> checkElementIdExists(@PathVariable String elementId) {
        boolean exists = reportElementService.existsByElementId(elementId);
        return ResponseEntity.ok(String.valueOf(exists));
    }


}
