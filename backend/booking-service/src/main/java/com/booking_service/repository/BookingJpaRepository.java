package com.booking_service.repository;

import com.booking_service.model.BookingEntity;

import com.booking_service.model.BookingStatus;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookingJpaRepository extends JpaRepository<BookingEntity, Long> {

    List<BookingEntity> findByUserId(String userId);

    List<BookingEntity> findByTravelId(Long travelId);
    
    boolean existsByUserIdAndTravelIdAndStatus(String userId, Long travelId, BookingStatus status);
}