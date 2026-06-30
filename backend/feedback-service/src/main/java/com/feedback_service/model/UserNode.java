package com.feedback_service.model;

import lombok.*;
import org.springframework.data.neo4j.core.schema.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Node("User")
public class UserNode {

    @Id
    private Long id;

    private String name;
    private String email;
    private String role;
}