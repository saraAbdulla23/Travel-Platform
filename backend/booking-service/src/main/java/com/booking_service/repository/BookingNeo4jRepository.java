package com.booking_service.repository;

import com.booking_service.model.BookingNode;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;

public interface BookingNeo4jRepository extends Neo4jRepository<BookingNode, Long> {

    // ✅ CREATE BOOKED RELATION
    @Query("""
        MATCH (u:User {id: $userId}), (t:Travel {travelId: $travelId})
        MERGE (u)-[:BOOKED]->(t)
    """)
    void createBookingRelation(@Param("userId") Long userId,
                               @Param("travelId") Long travelId);

    // ✅ DELETE BOOKED RELATION
    @Query("""
        MATCH (u:User {id: $userId})-[r:BOOKED]->(t:Travel {travelId: $travelId})
        DELETE r
    """)
    void deleteBookingRelation(@Param("userId") Long userId,
                               @Param("travelId") Long travelId);

    // ✅ CREATE PARTICIPATED RELATION
    @Query("""
        MATCH (u:User {id: $userId}), (t:Travel {travelId: $travelId})
        MERGE (u)-[:PARTICIPATED]->(t)
    """)
    void createParticipationRelation(@Param("userId") Long userId,
                                     @Param("travelId") Long travelId);

    // (Optional) delete participation if cancelled
    @Query("""
        MATCH (u:User {id: $userId})-[r:PARTICIPATED]->(t:Travel {travelId: $travelId})
        DELETE r
    """)
    void deleteParticipationRelation(@Param("userId") Long userId,
                                     @Param("travelId") Long travelId);
}