package com.feedback_service.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "feedbacks",
       uniqueConstraints = @UniqueConstraint(columnNames = {"userId", "travelId"}))
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FeedbackEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String userId;

    private Long travelId;

    private int rating; // 1–5

    private String comment;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;
}