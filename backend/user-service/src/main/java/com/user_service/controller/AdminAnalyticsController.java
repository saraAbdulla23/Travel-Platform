package com.user_service.controller;

import com.user_service.dto.ManagerPerformanceDTO;
import com.user_service.service.AdminAnalyticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("users/admin")
@RequiredArgsConstructor
public class AdminAnalyticsController {

    private final AdminAnalyticsService adminService;

    @GetMapping("/top-managers")
    public ResponseEntity<List<ManagerPerformanceDTO>> topManagers(
            @RequestHeader("Authorization") String token
    ) {
        return ResponseEntity.ok(adminService.getTopManagers(token));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<Map<String, Object>> dashboard(
            @RequestHeader("Authorization") String token
    ) {
        return ResponseEntity.ok(adminService.getDashboardOverview(token));
    }
}