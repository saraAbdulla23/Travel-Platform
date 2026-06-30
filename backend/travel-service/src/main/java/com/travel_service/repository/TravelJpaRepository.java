package com.travel_service.repository;

import com.travel_service.model.TravelEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TravelJpaRepository extends JpaRepository<TravelEntity, Long> {

    List<TravelEntity> findByLocationContainingIgnoreCase(String location);

    List<TravelEntity> findByPriceBetween(double min, double max);

    List<TravelEntity> findByDuration(int duration);
}