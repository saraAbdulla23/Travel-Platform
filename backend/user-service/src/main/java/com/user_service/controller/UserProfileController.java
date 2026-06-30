package com.user_service.controller;

import com.user_service.model.UserProfile;
import com.user_service.service.AuthService;
import com.user_service.service.UserProfileService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/profiles")
@RequiredArgsConstructor
public class UserProfileController {

    private final UserProfileService profileService;
    private final AuthService authService;

    @GetMapping("/me")
    public UserProfile getMyProfile() {
        Long userId = authService.getCurrentUser().getId();
        return profileService.getProfile(userId);
    }

    @PutMapping("/me")
    public UserProfile updateMyProfile(@RequestBody UserProfile profile) {
        Long userId = authService.getCurrentUser().getId();
        return profileService.updateProfile(userId, profile);
    }

    // Admin or system updates stats (optional internal use)
    @PutMapping("/{userId}/stats")
    public void updateStats(
            @PathVariable Long userId,
            @RequestParam int trips,
            @RequestParam int cancellations
    ) {
        profileService.updateTravelerStats(userId, trips, cancellations);
    }
}