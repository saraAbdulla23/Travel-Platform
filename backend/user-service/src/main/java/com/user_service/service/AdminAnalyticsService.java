package com.user_service.service;

import com.user_service.dto.ManagerPerformanceDTO;
import com.user_service.model.User;
import com.user_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AdminAnalyticsService {

    private final UserRepository userRepository;
    private final RestTemplate restTemplate;

    private static final String BOOKING_SERVICE = "http://booking-service/api/bookings/internal";
    private static final String FEEDBACK_SERVICE = "http://feedback-service/api/feedbacks/internal";
    private static final String TRAVEL_SERVICE = "http://travel-service/api/travels/internal";

    // ================= AUTH =================
    private HttpEntity<Void> buildAuthEntity(String token) {
        HttpHeaders headers = new HttpHeaders();
        headers.set("Authorization", token);
        return new HttpEntity<>(headers);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> fetchMap(String url, String token) {
        ResponseEntity<Map> res = restTemplate.exchange(
                url,
                HttpMethod.GET,
                buildAuthEntity(token),
                Map.class
        );
        return res.getBody() != null ? res.getBody() : new HashMap<>();
    }

    // ================= SAFE PARSERS =================
    private double safeDouble(Map<String, Object> map, String key) {
        Object v = map.get(key);
        if (v == null) return 0.0;

        if (v instanceof Number n) return n.doubleValue();

        try {
            return Double.parseDouble(v.toString());
        } catch (Exception e) {
            return 0.0;
        }
    }

    private int safeInt(Map<String, Object> map, String key) {
        Object v = map.get(key);
        if (v == null) return 0;

        if (v instanceof Number n) return n.intValue();

        try {
            return (int) Double.parseDouble(v.toString());
        } catch (Exception e) {
            return 0;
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

    // ================= TOP MANAGERS =================
    public List<ManagerPerformanceDTO> getTopManagers(String token) {

        List<User> managers = userRepository.findAll()
                .stream()
                .filter(u -> u.getRole().name().contains("MANAGER"))
                .toList();

        Map<String, Object> travelManagerMap =
                fetchMap(TRAVEL_SERVICE + "/travel-manager-map", token);

        Map<String, Object> incomeMap =
                fetchMap(BOOKING_SERVICE + "/income-map", token);

        Map<String, Object> bookingMap =
                fetchMap(BOOKING_SERVICE + "/count-map", token);

        Map<String, Object> ratingMap =
                fetchMap(FEEDBACK_SERVICE + "/travel-ratings", token);

        // ================= AGGREGATION =================
        Map<Long, Double> incomeByManager = new HashMap<>();
        Map<Long, Double> ratingByManager = new HashMap<>();
        Map<Long, Integer> bookingByManager = new HashMap<>();
        Map<Long, Integer> travelByManager = new HashMap<>();

        for (Map.Entry<String, Object> entry : travelManagerMap.entrySet()) {

            Long travelId = parseLong(entry.getKey());
            Long managerId = parseLong(entry.getValue());

            if (travelId == null || managerId == null) continue;

            double income = safeDouble(incomeMap, travelId.toString());
            double rating = safeDouble(ratingMap, travelId.toString());
            int bookings = safeInt(bookingMap, travelId.toString());

            incomeByManager.merge(managerId, income, Double::sum);
            ratingByManager.merge(managerId, rating, Double::sum);
            bookingByManager.merge(managerId, bookings, Integer::sum);
            travelByManager.merge(managerId, 1, Integer::sum);
        }

        // ================= RESULT =================
        return managers.stream().map(m -> {

            Long id = m.getId();

            double income = incomeByManager.getOrDefault(id, 0.0);
            double ratingSum = ratingByManager.getOrDefault(id, 0.0);
            int bookings = bookingByManager.getOrDefault(id, 0);
            int travels = travelByManager.getOrDefault(id, 0);

            double avgRating = travels == 0 ? 0.0 : ratingSum / travels;

            ManagerPerformanceDTO dto = new ManagerPerformanceDTO();
            dto.setManagerId(id);
            dto.setName(m.getName());

            // ================= REAL METRICS =================
            dto.setTotalIncome(income);
            dto.setTotalBookings(bookings);
            dto.setTotalTravels(travels);
            dto.setAverageRating(avgRating);

            // ================= SCORE =================
            double score =
                    (income * 0.6) +
                    (avgRating * 20) +
                    (bookings * 2) +
                    (travels * 10);

            dto.setPerformanceScore(score);

            return dto;

        }).sorted(Comparator.comparingDouble(
                ManagerPerformanceDTO::getPerformanceScore
        ).reversed()).toList();
    }

    // ================= DASHBOARD =================
    public Map<String, Object> getDashboardOverview(String token) {

        Map<String, Object> dashboard = new HashMap<>();

        List<User> users = userRepository.findAll();

        long totalUsers = users.size();

        long totalManagers = users.stream()
                .filter(u -> u.getRole().name().contains("MANAGER"))
                .count();

        Map<String, Object> bookingCount =
                fetchMap(BOOKING_SERVICE + "/count-map", token);

        Map<String, Object> incomeMap =
                fetchMap(BOOKING_SERVICE + "/income-map", token);

        long totalTravelers = bookingCount.size();

        double totalRevenue = incomeMap.values()
                .stream()
                .mapToDouble(v -> {
                    if (v instanceof Number n) return n.doubleValue();
                    try {
                        return Double.parseDouble(v.toString());
                    } catch (Exception e) {
                        return 0.0;
                    }
                })
                .sum();

        dashboard.put("totalUsers", totalUsers);
        dashboard.put("totalManagers", totalManagers);
        dashboard.put("totalTravelers", totalTravelers);
        dashboard.put("totalRevenue", totalRevenue);

        return dashboard;
    }
}