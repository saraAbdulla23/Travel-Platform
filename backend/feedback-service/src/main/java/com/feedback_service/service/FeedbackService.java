package com.feedback_service.service;

import com.feedback_service.dto.*;
import com.feedback_service.exception.*;
import com.feedback_service.model.FeedbackEntity;
import com.feedback_service.repository.FeedbackRepository;
import com.feedback_service.repository.FeedbackNeo4jRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class FeedbackService {

    private final FeedbackRepository repo;
    private final FeedbackNeo4jRepository neoRepo;
    private final RestTemplate restTemplate;

    private static final String BOOKING_SERVICE =
            "http://BOOKING-SERVICE/api/bookings";

    private static final String TRAVEL_SERVICE =
            "http://TRAVEL-SERVICE/api/travels";

    // ================= JWT =================

    private Jwt getJwt() {
        return (Jwt) SecurityContextHolder.getContext()
                .getAuthentication()
                .getPrincipal();
    }

    private String getUserId() {
        return getJwt().getClaimAsString("userId");
    }

    // ================= CREATE =================

    @Transactional
    public FeedbackDTO createFeedback(FeedbackRequestDTO request) {

        String userId = getUserId();

        if (repo.existsByUserIdAndTravelId(userId, request.getTravelId())) {
            throw new DuplicateFeedbackException();
        }

        if (!isUserAllowed(userId, request.getTravelId())) {
            throw new UnauthorizedFeedbackException();
        }

        FeedbackEntity entity = new FeedbackEntity();
        entity.setUserId(userId);
        entity.setTravelId(request.getTravelId());
        entity.setRating(request.getRating());
        entity.setComment(request.getComment());
        entity.setCreatedAt(LocalDateTime.now());

        entity = repo.save(entity);

        neoRepo.createRatedRelation(
                Long.valueOf(userId),
                request.getTravelId(),
                request.getRating(),
                request.getComment()
        );

        return map(entity);
    }

    // ================= UPDATE =================

    @Transactional
    public FeedbackDTO updateFeedback(Long feedbackId, FeedbackRequestDTO request) {

        String userId = getUserId();

        FeedbackEntity entity = repo.findById(feedbackId)
                .orElseThrow(() -> new FeedbackNotFoundException(feedbackId));

        if (!entity.getUserId().equals(userId)) {
            throw new UnauthorizedFeedbackException();
        }

        entity.setRating(request.getRating());
        entity.setComment(request.getComment());
        entity.setUpdatedAt(LocalDateTime.now());

        repo.save(entity);

        neoRepo.updateRatedRelation(
                Long.valueOf(userId),
                entity.getTravelId(),
                request.getRating(),
                request.getComment()
        );

        return map(entity);
    }

    // ================= DELETE =================

    @Transactional
    public void deleteFeedback(Long feedbackId) {

        String userId = getUserId();

        FeedbackEntity entity = repo.findById(feedbackId)
                .orElseThrow(() -> new FeedbackNotFoundException(feedbackId));

        if (!entity.getUserId().equals(userId)) {
            throw new UnauthorizedFeedbackException();
        }

        repo.delete(entity);

        neoRepo.deleteRatedRelation(
                Long.valueOf(userId),
                entity.getTravelId()
        );
    }

    // ================= USER =================

    public List<FeedbackDTO> getByTravel(Long travelId) {
        return repo.findByTravelId(travelId)
                .stream()
                .map(this::map)
                .toList();
    }

    public List<FeedbackDTO> getMyFeedbacks() {
        return repo.findByUserId(getUserId())
                .stream()
                .map(this::map)
                .toList();
    }

    // ================= TRAVEL RATING =================

    public TravelRatingDTO getTravelRating(Long travelId) {

        List<FeedbackEntity> list = repo.findByTravelId(travelId);

        double avg = list.stream()
                .mapToInt(FeedbackEntity::getRating)
                .average()
                .orElse(0.0);

        TravelRatingDTO dto = new TravelRatingDTO();
        dto.setTravelId(travelId);
        dto.setAverageRating(avg);
        dto.setTotalReviews(list.size());

        return dto;
    }

    // ================= 🔥 NEW: MANAGER FEEDBACK =================

    public List<FeedbackDTO> getByManager(Long managerId) {

        Map<Long, Long> travelToManager = fetchTravelManagerMap();

        return repo.findAll().stream()
                .filter(f -> managerId.equals(travelToManager.get(f.getTravelId())))
                .map(this::map)
                .toList();
    }

    public ManagerRatingDTO getManagerRating(Long managerId) {

        Map<Long, Long> travelToManager = fetchTravelManagerMap();

        List<Integer> ratings = repo.findAll().stream()
                .filter(f -> managerId.equals(travelToManager.get(f.getTravelId())))
                .map(FeedbackEntity::getRating)
                .toList();

        double avg = ratings.stream()
                .mapToInt(i -> i)
                .average()
                .orElse(0.0);

        ManagerRatingDTO dto = new ManagerRatingDTO();
        dto.setManagerId(managerId);
        dto.setAverageRating(avg);
        dto.setTotalReviews(ratings.size());

        return dto;
    }

    // ================= TRAVEL → MANAGER MAP =================

    private Map<Long, Long> fetchTravelManagerMap() {

        try {
            ResponseEntity<List> response = restTemplate.exchange(
                    TRAVEL_SERVICE,
                    HttpMethod.GET,
                    new HttpEntity<>(authHeaders()),
                    List.class
            );
    
            List<Map> travels = response.getBody();
    
            if (travels == null) return Collections.emptyMap();
    
            Map<Long, Long> map = new HashMap<>();
    
            for (Map t : travels) {
    
                if (t == null || t.get("id") == null || t.get("userId") == null)
                    continue;
    
                Long travelId = Long.valueOf(t.get("id").toString());
                Long managerId = Long.valueOf(t.get("userId").toString());
    
                map.put(travelId, managerId);
            }
    
            return map;
    
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }
    // ================= ANALYTICS =================

    public Map<Long, Double> getAverageRatingPerTravel() {

        return repo.findAll().stream()
                .collect(Collectors.groupingBy(
                        FeedbackEntity::getTravelId,
                        Collectors.averagingInt(FeedbackEntity::getRating)
                ));
    }

    public Map<Long, Double> getAverageRatingPerManager() {

        Map<Long, Long> travelToManager = fetchTravelManagerMap();

        Map<Long, List<Integer>> grouped = new HashMap<>();

        for (FeedbackEntity f : repo.findAll()) {

            Long managerId = travelToManager.get(f.getTravelId());
            if (managerId == null) continue;

            grouped.computeIfAbsent(managerId, k -> new ArrayList<>())
                    .add(f.getRating());
        }

        Map<Long, Double> result = new HashMap<>();

        for (var e : grouped.entrySet()) {
            result.put(
                    e.getKey(),
                    e.getValue().stream().mapToInt(i -> i).average().orElse(0)
            );
        }

        return result;
    }

    // ================= VALIDATION =================

    private boolean isUserAllowed(String userId, Long travelId) {
        try {
            ResponseEntity<Boolean> response = restTemplate.exchange(
                    BOOKING_SERVICE + "/validate?userId=" + userId + "&travelId=" + travelId,
                    HttpMethod.GET,
                    new HttpEntity<>(authHeaders()),
                    Boolean.class
            );

            return Boolean.TRUE.equals(response.getBody());

        } catch (Exception e) {
            throw new ExternalServiceException("Booking validation failed");
        }
    }

    // ================= HELPERS =================

    private HttpHeaders authHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(getJwt().getTokenValue());
        return headers;
    }

    private FeedbackDTO map(FeedbackEntity entity) {
        FeedbackDTO dto = new FeedbackDTO();
        dto.setId(entity.getId());
        dto.setUserId(entity.getUserId());
        dto.setTravelId(entity.getTravelId());
        dto.setRating(entity.getRating());
        dto.setComment(entity.getComment());
        dto.setCreatedAt(entity.getCreatedAt());
        return dto;
    }
    public List<FeedbackDTO> getAllFeedbacks() {
        return repo.findAll()
                .stream()
                .map(this::map)
                .toList();
    }
}