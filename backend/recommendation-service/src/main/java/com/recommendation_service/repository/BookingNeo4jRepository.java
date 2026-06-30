package com.recommendation_service.repository;

import com.recommendation_service.dto.TravelRecommendationDTO;
import java.util.List;
import java.util.Map;

public interface BookingNeo4jRepository {
    List<TravelRecommendationDTO> executeCypher(String cypherQuery, Map<String, Object> params);
}