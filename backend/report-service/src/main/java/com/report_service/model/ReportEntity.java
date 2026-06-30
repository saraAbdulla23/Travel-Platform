package com.report_service.model;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "reports")
@Data  // Lombok annotation to generate getters, setters, toString, equals, and hashCode
@NoArgsConstructor  // Lombok annotation for no-args constructor
@AllArgsConstructor  // Lombok annotation for all-args constructor
public class ReportEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String description;
    private Long reporterId;
    private String status;  // Example: "OPEN", "IN_PROGRESS", "RESOLVED"
    private Long assignedUserId;  // The person managing the report
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // New fields
    private String reportType;  // "USER_REPORT" or "CONTENT_REPORT"
    private Long reportedUserId;  // For reporting against a user (null for content reports)
    private Long travelContentId;  // For reporting content (null for user reports)
}