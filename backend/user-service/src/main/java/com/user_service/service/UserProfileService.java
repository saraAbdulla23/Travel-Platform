package com.user_service.service;

import com.user_service.model.UserProfile;
import com.user_service.repository.UserProfileRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserProfileService {

    private final UserProfileRepository repository;

    public UserProfile getProfile(Long userId) {
        return repository.findById(userId)
                .orElseGet(() -> createDefaultProfile(userId));
    }

    public UserProfile createDefaultProfile(Long userId) {
        UserProfile profile = new UserProfile();
        profile.setUserId(userId);
        profile.setTripsCompleted(0);
        profile.setCancellations(0);
        profile.setReportsMade(0);
        profile.setManagerRating(0);
        profile.setTotalIncome(0);
        profile.setTotalTravelsCreated(0);
        return repository.save(profile);
    }

    public UserProfile updateProfile(Long userId, UserProfile updated) {
        UserProfile profile = getProfile(userId);

        profile.setProfileImageUrl(updated.getProfileImageUrl());
        profile.setPhoneNumber(updated.getPhoneNumber());
        profile.setPreferredPaymentMethod(updated.getPreferredPaymentMethod());

        return repository.save(profile);
    }

    public void updateTravelerStats(Long userId, int trips, int cancellations) {
        UserProfile profile = getProfile(userId);
        profile.setTripsCompleted(trips);
        profile.setCancellations(cancellations);
        repository.save(profile);
    }
}