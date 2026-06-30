package com.feedback_service.dto;

import lombok.*;

@Data
public class FeedbackRequestDTO {
    private Long travelId;
    private int rating;
    private String comment;
}