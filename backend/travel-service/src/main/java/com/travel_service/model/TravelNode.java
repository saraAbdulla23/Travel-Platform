package com.travel_service.model;

import lombok.*;
import org.springframework.data.neo4j.core.schema.*;

import java.util.List;

@Node("Travel")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TravelNode {

    @Id
    @GeneratedValue
    private Long id;

    private Long travelId;

    private String startDate;
    private String endDate;
    private int duration;

    private String accommodation;
    private String transportation;

    private String location;
    private double price;
    private int capacity;

    // ✅ CREATOR
    @Relationship(type = "CREATED_BY", direction = Relationship.Direction.OUTGOING)
    private UserNode creator;

    // ✅ USERS WHO BOOKED
    @Relationship(type = "BOOKED", direction = Relationship.Direction.INCOMING)
    private List<UserNode> bookedUsers;

    // ✅ USERS WHO PARTICIPATED
    @Relationship(type = "PARTICIPATED", direction = Relationship.Direction.INCOMING)
    private List<UserNode> participants;

    private List<String> destinations;
    private List<String> activities;

    // ✅ NEW: SIMILAR TRAVELS
    // @Relationship(type = "SIMILAR_TO", direction = Relationship.Direction.UNDIRECTED)
    @Relationship(type = "SIMILAR_TO")
    private List<TravelNode> similarTravels;
}