package com.report_service.service;

import com.report_service.dto.ReportDTO;
import com.report_service.model.ReportEntity;
import com.report_service.repository.ReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ReportService {

    private final ReportRepository reportRepository;

    // ================= SECURITY =================

    private Jwt getJwt() {
        return (Jwt) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
    }

    private Long getUserId() {
        return Long.valueOf(getJwt().getClaimAsString("userId"));
    }

    // ================= CREATE =================

    @Transactional
    public ReportDTO createReport(ReportDTO dto) {

        ReportEntity entity = new ReportEntity();

        entity.setTitle(dto.getTitle());
        entity.setDescription(dto.getDescription());
        entity.setReporterId(getUserId());

        entity.setStatus("OPEN");

        // normalize type (IMPORTANT FIX)
        entity.setReportType(
                dto.getReportType() != null
                        ? dto.getReportType().toUpperCase()
                        : null
        );

        entity.setAssignedUserId(dto.getAssignedUserId());
        entity.setReportedUserId(dto.getReportedUserId());
        entity.setTravelContentId(dto.getTravelContentId());

        entity.setCreatedAt(LocalDateTime.now());
        entity.setUpdatedAt(LocalDateTime.now());

        return mapToDTO(reportRepository.save(entity));
    }

    // ================= GET ALL =================

    public List<ReportDTO> getAllReports() {
        return reportRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // ================= GET BY ID =================

    public ReportDTO getReportById(Long id) {
        ReportEntity entity = reportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Report not found"));

        return mapToDTO(entity);
    }

    // ================= UPDATE =================

    @Transactional
    public ReportDTO updateReport(Long id, ReportDTO dto) {

        ReportEntity entity = reportRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Report not found"));

        entity.setTitle(dto.getTitle());
        entity.setDescription(dto.getDescription());
        entity.setAssignedUserId(dto.getAssignedUserId());
        entity.setStatus(dto.getStatus());
        entity.setUpdatedAt(LocalDateTime.now());

        return mapToDTO(reportRepository.save(entity));
    }

    // ================= DELETE =================

    @Transactional
    public void deleteReport(Long id) {
        reportRepository.deleteById(id);
    }

    // ================= FILTER BY STATUS (CASE INSENSITIVE FIX) =================

    public List<ReportDTO> filterByStatus(String status) {

        if (status == null) return List.of();

        String normalized = status.toUpperCase();

        return reportRepository.findAll()
                .stream()
                .filter(r -> r.getStatus() != null
                        && r.getStatus().equalsIgnoreCase(normalized))
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // ================= FILTER BY TYPE (FIXED) =================

    public List<ReportDTO> filterByReportType(String type) {

        if (type == null) return List.of();

        String normalized = type.toUpperCase();

        return reportRepository.findAll()
                .stream()
                .filter(r -> r.getReportType() != null
                        && r.getReportType().equalsIgnoreCase(normalized))
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    // ================= MAPPER =================

    private ReportDTO mapToDTO(ReportEntity entity) {

        ReportDTO dto = new ReportDTO();

        dto.setId(entity.getId());
        dto.setTitle(entity.getTitle());
        dto.setDescription(entity.getDescription());
        dto.setReporterId(entity.getReporterId());
        dto.setStatus(entity.getStatus());
        dto.setAssignedUserId(entity.getAssignedUserId());
        dto.setReportType(entity.getReportType());
        dto.setReportedUserId(entity.getReportedUserId());
        dto.setTravelContentId(entity.getTravelContentId());

        dto.setCreatedAt(entity.getCreatedAt() != null ? entity.getCreatedAt().toString() : null);
        dto.setUpdatedAt(entity.getUpdatedAt() != null ? entity.getUpdatedAt().toString() : null);

        return dto;
    }
}