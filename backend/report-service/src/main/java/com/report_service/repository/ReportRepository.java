package com.report_service.repository;

import com.report_service.model.ReportEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ReportRepository extends JpaRepository<ReportEntity, Long> {

    List<ReportEntity> findByStatus(String status);  // Filter reports by status

    List<ReportEntity> findByReportType(String reportType);  // Filter reports by type
}