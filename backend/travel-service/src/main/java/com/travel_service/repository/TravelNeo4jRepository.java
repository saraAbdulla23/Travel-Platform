package com.travel_service.repository;

import com.travel_service.model.TravelNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface TravelNeo4jRepository extends Neo4jRepository<TravelNode, Long> {

    Optional<TravelNode> findByTravelId(Long travelId);

    // ================= SIMILARITY ENGINE =================

    @Query("""
        MATCH (t1:Travel {travelId: $travelId}), (t2:Travel)
        WHERE t1.travelId <> t2.travelId

        OPTIONAL MATCH (t1)-[:CREATED_BY]->(u)<-[:CREATED_BY]-(t2)

        WITH t1, t2, u
        WHERE 
            u IS NOT NULL OR
            ANY(dest IN t1.destinations WHERE dest IN t2.destinations) OR
            ANY(act IN t1.activities WHERE act IN t2.activities)

        MERGE (t1)-[:SIMILAR_TO]->(t2)
    """)
    void createSimilarityForOne(@Param("travelId") Long travelId);

    @Query("""
        MATCH (t1:Travel), (t2:Travel)
        WHERE t1.travelId < t2.travelId

        OPTIONAL MATCH (t1)-[:CREATED_BY]->(u)<-[:CREATED_BY]-(t2)

        WITH t1, t2, u
        WHERE 
            u IS NOT NULL OR
            ANY(dest IN t1.destinations WHERE dest IN t2.destinations) OR
            ANY(act IN t1.activities WHERE act IN t2.activities)

        MERGE (t1)-[:SIMILAR_TO]->(t2)
    """)
    void rebuildAllSimilarities();

    // ================= SUBSCRIBERS =================

    @Query("""
        MATCH (u:User)-[:BOOKED]->(t:Travel {travelId: $travelId})
        RETURN DISTINCT u.id
    """)
    List<Long> findBookedUsers(@Param("travelId") Long travelId);

    @Query("""
        MATCH (u:User)-[:PARTICIPATES]->(t:Travel {travelId: $travelId})
        RETURN DISTINCT u.id
    """)
    List<Long> findParticipants(@Param("travelId") Long travelId);

    // ================= RELATIONSHIP CREATION =================

    @Query("""
        MATCH (u:User {id: $userId}), (t:Travel {travelId: $travelId})
        MERGE (u)-[:BOOKED]->(t)
    """)
    void createBookingRelation(@Param("userId") Long userId,
                               @Param("travelId") Long travelId);

    @Query("""
        MATCH (u:User {id: $userId}), (t:Travel {travelId: $travelId})
        MERGE (u)-[:PARTICIPATES]->(t)
    """)
    void createParticipationRelation(@Param("userId") Long userId,
                                     @Param("travelId") Long travelId);

    // ================= RECOMMENDATIONS (REQUIRED FOR PHASE) =================

    @Query("""
        MATCH (u:User {id: $userId})-[:PARTICIPATES|BOOKED]->(t:Travel)-[:SIMILAR_TO]->(rec:Travel)
        WHERE rec.travelId <> t.travelId
        RETURN DISTINCT rec
        LIMIT 10
    """)
    List<TravelNode> findRecommendedTravels(@Param("userId") Long userId);
}