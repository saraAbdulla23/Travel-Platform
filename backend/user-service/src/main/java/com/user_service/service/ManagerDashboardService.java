package com.user_service.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ManagerDashboardService {

    private final RestTemplate restTemplate;

    private static final String BOOKING_SERVICE = "http://booking-service/api/bookings/internal";
    private static final String TRAVEL_SERVICE = "http://travel-service/api/travels/internal";

    private HttpEntity<Void> buildAuth(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", token);
        return new HttpEntity<>(headers);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> fetch(String url, String token) {
        ResponseEntity<Map> res = restTemplate.exchange(
                url,
                HttpMethod.GET,
                buildAuth(token),
                Map.class
        );
        return res.getBody() != null ? res.getBody() : new HashMap<>();
    }

    private double parse(Object v) {
        if (v == null) return 0.0;
        try {
            return Double.parseDouble(v.toString());
        } catch (Exception e) {
            return 0.0;
        }
    }

    private Long parseLong(Object v) {
        if (v == null) return null;
        try {
            return Long.parseLong(v.toString());
        } catch (Exception e) {
            return null;
        }
    }

    // ===================== MAIN DASHBOARD =====================

    public Map<String, Object> getDashboard(String token) {

        Map<String, Object> travelManagerMap =
                fetch(TRAVEL_SERVICE + "/travel-manager-map", token);

        Map<String, Object> incomeMap =
                fetch(BOOKING_SERVICE + "/income-map", token);

        Map<String, Object> bookingMap =
                fetch(BOOKING_SERVICE + "/count-map", token);

        Map<Long, Double> incomeByManager = new HashMap<>();
        Map<Long, Integer> travelerByManager = new HashMap<>();
        Map<Long, Integer> travelCount = new HashMap<>();

        for (Map.Entry<String, Object> entry : travelManagerMap.entrySet()) {

            Long travelId = parseLong(entry.getKey());
            Long managerId = parseLong(entry.getValue());

            if (travelId == null || managerId == null) continue;

            double income = parse(incomeMap.get(travelId.toString()));
            int bookings = (int) parse(bookingMap.get(travelId.toString()));

            incomeByManager.merge(managerId, income, Double::sum);
            travelerByManager.merge(managerId, bookings, Integer::sum);
            travelCount.merge(managerId, 1, Integer::sum);
        }

        // assume single manager per request (from JWT later if needed)
        Long managerId = incomeByManager.keySet().stream().findFirst().orElse(0L);

        Map<String, Object> result = new HashMap<>();
        result.put("totalIncome", incomeByManager.getOrDefault(managerId, 0.0));
        result.put("totalTravels", travelCount.getOrDefault(managerId, 0));
        result.put("totalTravelers", travelerByManager.getOrDefault(managerId, 0));

        return result;
    }
}