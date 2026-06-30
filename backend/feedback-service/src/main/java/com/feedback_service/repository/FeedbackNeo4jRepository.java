package com.feedback_service.repository;

import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;

import com.feedback_service.model.*;

public interface FeedbackNeo4jRepository
        extends Neo4jRepository<FeedbackNode, Long> {

    // ================= CREATE RATED RELATION =================
    @Query("""
        MATCH (u:User {id: $userId}), (t:Travel {travelId: $travelId})
        MERGE (u)-[r:RATED]->(t)
        SET r.rating = $rating,
            r.comment = $comment,
            r.createdAt = datetime()
    """)
    void createRatedRelation(@Param("userId") Long userId,
                             @Param("travelId") Long travelId,
                             @Param("rating") int rating,
                             @Param("comment") String comment);

    // ================= UPDATE RATED RELATION =================
    @Query("""
        MATCH (u:User {id: $userId})-[r:RATED]->(t:Travel {travelId: $travelId})
        SET r.rating = $rating,
            r.comment = $comment
    """)
    void updateRatedRelation(@Param("userId") Long userId,
                             @Param("travelId") Long travelId,
                             @Param("rating") int rating,
                             @Param("comment") String comment);

    // ================= DELETE RATED RELATION =================
    @Query("""
        MATCH (u:User {id: $userId})-[r:RATED]->(t:Travel {travelId: $travelId})
        DELETE r
    """)
    void deleteRatedRelation(@Param("userId") Long userId,
                             @Param("travelId") Long travelId);
}