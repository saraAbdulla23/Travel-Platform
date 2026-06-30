package com.feedback_service.dto;

import lombok.*;

@Data
public class TravelRatingDTO {
    private Long travelId;
    private double averageRating;
    private long totalReviews;
}