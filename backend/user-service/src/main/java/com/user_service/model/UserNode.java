package com.user_service.model;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.neo4j.core.schema.Node;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Node("User")
public class UserNode {

    @Id
    private Long id; // SAME ID as PostgreSQL user

    private String name;
    private String email;
    private String role;
}