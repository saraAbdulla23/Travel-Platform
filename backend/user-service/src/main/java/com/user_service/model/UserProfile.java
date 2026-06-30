package com.user_service.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "user_profiles")
public class UserProfile {

    @Id
    private Long userId; // same as User ID (1-1 mapping)

    private String profileImageUrl;

    private String phoneNumber;

    private String preferredPaymentMethod; // Stripe, PayPal, etc.

    // ===== Traveler stats =====
    private int tripsCompleted;
    private int cancellations;
    private int reportsMade;

    // ===== Manager stats =====
    private double managerRating;
    private int totalTravelsCreated;
    private double totalIncome;

    @ElementCollection
    private List<String> badges; // gamification bonus
}