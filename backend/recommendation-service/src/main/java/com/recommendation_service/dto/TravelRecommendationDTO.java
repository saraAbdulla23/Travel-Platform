package com.recommendation_service.dto;

import lombok.Data;

@Data
public class TravelRecommendationDTO {

    private Long travelId;

    private String destination;
    private String category;
    private String manager;

    private String title;
    private String url;
}