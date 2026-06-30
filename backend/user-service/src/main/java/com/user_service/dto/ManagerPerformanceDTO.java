package com.user_service.dto;

import lombok.Data;

@Data
public class ManagerPerformanceDTO {

    private Long managerId;
    private String name;

    private double totalIncome;
    private double averageRating;
    private int totalTravels;
    private long totalBookings;

    private double performanceScore;
}