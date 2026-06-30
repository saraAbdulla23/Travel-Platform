package com.recommendation_service.service;

import com.recommendation_service.dto.TravelRecommendationDTO;
import com.recommendation_service.repository.BookingNeo4jRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class RecommendationService {

    private final BookingNeo4jRepository neoRepo;

    // ================= USER RECOMMENDATIONS (BOOKED + RATED) =================
    public List<TravelRecommendationDTO> getSimilarTravels(Long userId) {

        String cypherQuery = """
            MATCH (u:User {id: $userId})

            // USER HISTORY (BOOKED + PARTICIPATED + HIGH RATED)
            MATCH (u)-[:BOOKED|PARTICIPATED]->(t:Travel)
            OPTIONAL MATCH (u)-[r:RATED]->(t)
            WHERE r.rating >= 4 OR r IS NULL

            // SIMILAR TRAVELS
            MATCH (t)-[:SIMILAR_TO]-(recommended:Travel)

            WHERE 
                NOT (u)-[:BOOKED|PARTICIPATED]->(recommended)
                AND recommended <> t

            RETURN DISTINCT
                recommended.travelId AS travelId,
                recommended.location AS location,
                recommended.activities AS activities,
                recommended.accommodation AS accommodation
            LIMIT 7
        """;

        return neoRepo.executeCypher(cypherQuery, Map.of("userId", userId));
    }

    // ================= PEOPLE LIKE YOU (WITH RATING BOOST) =================
    public List<TravelRecommendationDTO> getPeopleLikeYouAlsoBooked(Long userId) {

        String cypherQuery = """
            MATCH (u:User {id: $userId})

            // users who booked same travels
            MATCH (u)-[:BOOKED|PARTICIPATED]->(t:Travel)
            MATCH (other:User)-[:BOOKED|PARTICIPATED]->(t)
            WHERE other <> u

            // include HIGHLY RATED preference signal
            MATCH (other)-[r:RATED]->(recommended:Travel)

            WHERE 
                r.rating >= 4
                AND NOT (u)-[:BOOKED|PARTICIPATED]->(recommended)
                AND recommended <> t

            RETURN DISTINCT
                recommended.travelId AS travelId,
                recommended.location AS location,
                recommended.activities AS activities,
                recommended.accommodation AS accommodation
            LIMIT 7
        """;

        return neoRepo.executeCypher(cypherQuery, Map.of("userId", userId));
    }

    // ================= MANAGER BASED =================
    public List<TravelRecommendationDTO> getSimilarTravelsByManager(Long travelId) {

        String cypherQuery = """
            MATCH (t:Travel {travelId: $travelId})-[:CREATED_BY]->(u:User)
            MATCH (u)<-[:CREATED_BY]-(recommended:Travel)

            WHERE recommended <> t

            RETURN DISTINCT
                recommended.travelId AS travelId,
                recommended.location AS location,
                recommended.activities AS activities,
                recommended.accommodation AS accommodation
            LIMIT 5
        """;

        return neoRepo.executeCypher(cypherQuery, Map.of("travelId", travelId));
    }
}