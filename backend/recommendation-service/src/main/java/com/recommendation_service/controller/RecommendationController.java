package com.recommendation_service.controller;

import com.recommendation_service.dto.TravelRecommendationDTO;
import com.recommendation_service.service.RecommendationService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommendations")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TravelRecommendationDTO>> getUserRecommendations(@PathVariable Long userId) {
        return ResponseEntity.ok(recommendationService.getSimilarTravels(userId));
    }

    @GetMapping("/people-like-you/{userId}")
    public ResponseEntity<List<TravelRecommendationDTO>> getPeopleLikeYouAlsoBooked(@PathVariable Long userId) {
        return ResponseEntity.ok(recommendationService.getPeopleLikeYouAlsoBooked(userId));
    }

    @GetMapping("/similar-manager/{travelId}")
    public ResponseEntity<List<TravelRecommendationDTO>> getSimilarTravelsByManager(@PathVariable Long travelId) {
        return ResponseEntity.ok(recommendationService.getSimilarTravelsByManager(travelId));
    }
}