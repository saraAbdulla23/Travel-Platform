package com.feedback_service.dto;

import lombok.*;

import java.time.LocalDateTime;

@Data
public class FeedbackDTO {
    private Long id;
    private Long travelId;
    private String userId;
    private int rating;
    private String comment;
    private LocalDateTime createdAt;
}