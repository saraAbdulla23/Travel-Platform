package com.recommendation_service.repository;

import com.recommendation_service.dto.TravelRecommendationDTO;
import org.neo4j.driver.*;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public class BookingNeo4jRepositoryImpl implements BookingNeo4jRepository {

    private final Driver driver;

    public BookingNeo4jRepositoryImpl(Driver driver) {
        this.driver = driver;
    }

    @Override
    public List<TravelRecommendationDTO> executeCypher(String cypherQuery, Map<String, Object> params) {

        try (Session session = driver.session()) {

            Result result = session.run(cypherQuery, params);

            List<TravelRecommendationDTO> list = new ArrayList<>();

            while (result.hasNext()) {

                org.neo4j.driver.Record record = result.next();

                TravelRecommendationDTO dto = new TravelRecommendationDTO();

                dto.setTravelId(record.get("travelId").asLong());

                dto.setDestination(
                        record.get("location").isNull() ? null : record.get("location").asString()
                );

                dto.setCategory(
                        record.get("activities").isNull() ? null : record.get("activities").toString()
                );

                dto.setTitle(
                        record.get("accommodation").isNull() ? null : record.get("accommodation").asString()
                );

                dto.setManager(null);
                dto.setUrl(null);

                list.add(dto);
            }

            return list;
        }
    }
}