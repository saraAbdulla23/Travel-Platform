package com.feedback_service.dto;

import lombok.Data;

@Data
public class ManagerRatingDTO {

    private Long managerId;
    private double averageRating;
    private long totalReviews;
}