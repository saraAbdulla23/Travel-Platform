package com.report_service.dto;

import com.report_service.validation.ValidReportRequest;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
@ValidReportRequest
public class ReportDTO {

    private Long id;

    @NotBlank
    @Size(max = 255)
    private String title;

    @NotBlank
    @Size(max = 2000)
    private String description;

    /**
     * 🔥 SECURITY NOTE:
     * This is now IGNORED on input (set from JWT in service)
     * but kept for response mapping.
     */
    private Long reporterId;

    private String status; // OPEN, IN_PROGRESS, RESOLVED

    private Long assignedUserId;

    private String createdAt;
    private String updatedAt;

    // ================= REPORT TYPE =================

    /**
     * USER → report a user
     * TRAVEL → report travel content
     */
    @NotBlank
    private String reportType;

    /**
     * Used ONLY when reportType = USER
     */
    private Long reportedUserId;

    /**
     * Used ONLY when reportType = TRAVEL
     */
    private Long travelContentId;
}