package com.feedback_service.model;

import lombok.*;
import org.springframework.data.neo4j.core.schema.*;

import java.time.LocalDateTime;

@Node("Feedback")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackNode {

    @Id
    @GeneratedValue
    private Long id;

    private Long feedbackId;
    private Long userId;
    private Long travelId;

    private int rating;
    private String comment;

    private LocalDateTime createdAt;
}