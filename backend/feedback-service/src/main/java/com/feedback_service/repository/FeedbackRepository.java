package com.feedback_service.repository;

import com.feedback_service.model.FeedbackEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface FeedbackRepository extends JpaRepository<FeedbackEntity, Long> {

    List<FeedbackEntity> findByTravelId(Long travelId);

    List<FeedbackEntity> findByUserId(String userId);

    Optional<FeedbackEntity> findByUserIdAndTravelId(String userId, Long travelId);

    boolean existsByUserIdAndTravelId(String userId, Long travelId);
}