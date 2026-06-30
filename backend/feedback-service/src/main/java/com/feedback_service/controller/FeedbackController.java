package com.feedback_service.controller;

import com.feedback_service.dto.*;
import com.feedback_service.service.FeedbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/feedbacks")
@RequiredArgsConstructor
public class FeedbackController {

    private final FeedbackService service;

    // ================= USER APIs =================

    @PostMapping
    public ResponseEntity<FeedbackDTO> create(@RequestBody FeedbackRequestDTO request) {
        return ResponseEntity.ok(service.createFeedback(request));
    }

    @PutMapping("/{feedbackId}")
    public ResponseEntity<FeedbackDTO> update(
            @PathVariable Long feedbackId,
            @RequestBody FeedbackRequestDTO request
    ) {
        return ResponseEntity.ok(service.updateFeedback(feedbackId, request));
    }

    @DeleteMapping("/{feedbackId}")
    public ResponseEntity<String> delete(@PathVariable Long feedbackId) {
        service.deleteFeedback(feedbackId);
        return ResponseEntity.ok("Deleted successfully");
    }

    // ================= TRAVEL =================

    @GetMapping("/travel/{travelId}")
    public ResponseEntity<List<FeedbackDTO>> getByTravel(@PathVariable Long travelId) {
        return ResponseEntity.ok(service.getByTravel(travelId));
    }

    @GetMapping("/travel/{travelId}/rating")
    public ResponseEntity<TravelRatingDTO> getRating(@PathVariable Long travelId) {
        return ResponseEntity.ok(service.getTravelRating(travelId));
    }

    // ================= 🔥 NEW: MANAGER =================

    @GetMapping("/manager/{managerId}")
    public ResponseEntity<List<FeedbackDTO>> getByManager(@PathVariable Long managerId) {
        return ResponseEntity.ok(service.getByManager(managerId));
    }

    @GetMapping("/manager/{managerId}/rating")
    public ResponseEntity<ManagerRatingDTO> getManagerRating(@PathVariable Long managerId) {
        return ResponseEntity.ok(service.getManagerRating(managerId));
    }

    // ================= USER =================

    @GetMapping("/me")
    public ResponseEntity<List<FeedbackDTO>> myFeedbacks() {
        return ResponseEntity.ok(service.getMyFeedbacks());
    }

    // ================= ADMIN ANALYTICS =================

    @GetMapping("/internal/travel-ratings")
    public ResponseEntity<Map<Long, Double>> travelRatings() {
        return ResponseEntity.ok(service.getAverageRatingPerTravel());
    }

    @GetMapping("/internal/manager-ratings")
    public ResponseEntity<Map<Long, Double>> managerRatings() {
        return ResponseEntity.ok(service.getAverageRatingPerManager());
    }
    // ================= ADMIN =================

@GetMapping
public ResponseEntity<List<FeedbackDTO>> getAll() {
    return ResponseEntity.ok(service.getAllFeedbacks());
}
}