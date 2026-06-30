package com.user_service.service;

import com.user_service.dto.UserSummaryDTO;
import com.user_service.model.User;
import com.user_service.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserProfileService userProfileService;
    private final AuditLogService auditLogService;
    private final UserGraphService userGraphService; // ✅ NEW

    // ===================== READ =====================

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User getUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }

    // ===================== CREATE =====================

    @Transactional
    public User createUser(User newUser, String ip) {

        if (userRepository.findByEmail(newUser.getEmail()).isPresent()) {
            throw new RuntimeException("Email already exists");
        }

        newUser.setPassword(passwordEncoder.encode(newUser.getPassword()));

        User saved = userRepository.save(newUser);

        // ✅ SAVE TO NEO4J
        userGraphService.saveUserToGraph(saved);

        // 🧠 AUTO PROFILE CREATION
        userProfileService.createDefaultProfile(saved.getId());

        // 📊 AUDIT LOG
        auditLogService.log(
                saved.getId(),
                "USER_CREATED",
                "User created with role " + saved.getRole(),
                ip
        );

        return saved;
    }

    // ===================== UPDATE =====================

    @Transactional
    public User updateUser(Long id, User updatedUser, String ip) {

        User existing = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found"));

        String oldRole = existing.getRole().toString();

        existing.setName(updatedUser.getName());
        existing.setEmail(updatedUser.getEmail());
        existing.setRole(updatedUser.getRole());

        if (updatedUser.getPassword() != null && !updatedUser.getPassword().isEmpty()) {
            existing.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
        }

        User saved = userRepository.save(existing);

        // ✅ UPDATE NEO4J
        userGraphService.saveUserToGraph(saved);

        // 📊 AUDIT ROLE CHANGE
        if (!oldRole.equals(updatedUser.getRole().toString())) {
            auditLogService.log(
                    id,
                    "ROLE_CHANGED",
                    "Role changed from " + oldRole + " to " + updatedUser.getRole(),
                    ip
            );
        }

        return saved;
    }

    // ===================== DELETE =====================

    @Transactional
    public void deleteUser(Long id, String ip) {

        if (!userRepository.existsById(id)) {
            throw new RuntimeException("User not found with id: " + id);
        }

        userRepository.deleteById(id);

        // ✅ DELETE FROM NEO4J
        userGraphService.deleteUserFromGraph(id);

        auditLogService.log(
                id,
                "USER_DELETED",
                "User account deleted",
                ip
        );
    }

    // ===================== ANALYTICS =====================

public List<UserSummaryDTO> getUsersByRole(String role) {

    return userRepository.findAll()
            .stream()
            .filter(user -> user.getRole().name().equalsIgnoreCase(role))
            .map(this::mapToSummary)
            .toList();
}

private UserSummaryDTO mapToSummary(User user) {
    UserSummaryDTO dto = new UserSummaryDTO();
    dto.setId(user.getId());
    dto.setName(user.getName());
    dto.setRole(user.getRole().name());
    return dto;
}
}