package com.user_service.controller;

import com.user_service.dto.UserSummaryDTO;
import com.user_service.model.User;
import com.user_service.service.AuthService;
import com.user_service.service.UserService;
import com.user_service.service.ManagerDashboardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final AuthService authService;
    private final ManagerDashboardService managerDashboardService;

    // ===================== ADMIN =====================

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> getUsers(
            @RequestParam(required = false) String role) {

        if (role != null) {
            return ResponseEntity.ok(userService.getUsersByRole(role));
        }

        return ResponseEntity.ok(userService.getAllUsers());
    }

    @GetMapping("/internal/managers")
    public ResponseEntity<List<UserSummaryDTO>> getManagers() {
        return ResponseEntity.ok(userService.getUsersByRole("TRAVEL_MANAGER"));
    }

    // ===================== 🧭 TRAVEL MANAGER DASHBOARD =====================

    @GetMapping("/manager/dashboard")
    public ResponseEntity<Map<String, Object>> managerDashboard(
            @RequestHeader("Authorization") String token
    ) {
        return ResponseEntity.ok(managerDashboardService.getDashboard(token));
    }

    // ===================== USER MANAGEMENT =====================

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> createUser(
            @Valid @RequestBody User newUser,
            HttpServletRequest request) {

        return ResponseEntity.ok(
                userService.createUser(newUser, request.getRemoteAddr())
        );
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> updateUser(
            @PathVariable Long id,
            @RequestBody User updatedUser,
            HttpServletRequest request) {

        return ResponseEntity.ok(
                userService.updateUser(id, updatedUser, request.getRemoteAddr())
        );
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> deleteUser(
            @PathVariable Long id,
            HttpServletRequest request) {

        userService.deleteUser(id, request.getRemoteAddr());
        return ResponseEntity.ok("User deleted successfully");
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    // ===================== SELF SERVICE =====================

    @GetMapping("/me")
    public ResponseEntity<User> getCurrentUser() {
        return ResponseEntity.ok(authService.getCurrentUser());
    }

    @PutMapping("/me")
    public ResponseEntity<User> updateCurrentUser(
            @RequestBody User updatedUser,
            HttpServletRequest request) {

        User current = authService.getCurrentUser();

        return ResponseEntity.ok(
                userService.updateUser(current.getId(), updatedUser, request.getRemoteAddr())
        );
    }

    @DeleteMapping("/me")
    public ResponseEntity<String> deleteCurrentUser(
            HttpServletRequest request) {

        User current = authService.getCurrentUser();

        userService.deleteUser(current.getId(), request.getRemoteAddr());

        return ResponseEntity.ok("User deleted successfully");
    }
}