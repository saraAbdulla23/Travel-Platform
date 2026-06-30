package com.report_service.controller;

import com.report_service.dto.ReportDTO;
import com.report_service.service.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    // ================= CREATE =================
    @PostMapping
    public ResponseEntity<ReportDTO> createReport(@Valid @RequestBody ReportDTO reportDTO) {
        return ResponseEntity.ok(reportService.createReport(reportDTO));
    }

    // ================= GET ALL =================
    @GetMapping
    public ResponseEntity<List<ReportDTO>> getAllReports() {
        return ResponseEntity.ok(reportService.getAllReports());
    }

    // ================= GET BY ID =================
    @GetMapping("/{id}")
    public ResponseEntity<ReportDTO> getReportById(@PathVariable Long id) {
        return ResponseEntity.ok(reportService.getReportById(id));
    }

    // ================= UPDATE =================
    @PutMapping("/{id}")
    public ResponseEntity<ReportDTO> updateReport(
            @PathVariable Long id,
            @Valid @RequestBody ReportDTO reportDTO) {
        return ResponseEntity.ok(reportService.updateReport(id, reportDTO));
    }

    // ================= DELETE =================
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteReport(@PathVariable Long id) {
        reportService.deleteReport(id);
        return ResponseEntity.ok("Report deleted successfully");
    }

    // ================= FILTER BY STATUS =================
    @GetMapping("/filter/status")
    public ResponseEntity<List<ReportDTO>> filterByStatus(@RequestParam String status) {
        return ResponseEntity.ok(reportService.filterByStatus(status));
    }

    // ================= FILTER BY TYPE (FIXED) =================
    @GetMapping("/filter/type")
    public ResponseEntity<List<ReportDTO>> filterByReportType(@RequestParam String reportType) {
        return ResponseEntity.ok(reportService.filterByReportType(reportType));
    }
}