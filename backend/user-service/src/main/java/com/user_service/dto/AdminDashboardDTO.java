package com.user_service.dto;

import lombok.Data;

@Data
public class AdminDashboardDTO {

    private long totalUsers;
    private long totalManagers;
    private long totalTravels;
    private long totalBookings;

    private double monthlyRevenue;
    private double averageRating;

    private int activeReports;
}