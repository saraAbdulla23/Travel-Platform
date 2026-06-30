package com.user_service.service;

import com.user_service.model.User;
import com.user_service.model.UserNode;
import com.user_service.repository.UserNodeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserGraphService {

    private final UserNodeRepository userNodeRepository;

    public void saveUserToGraph(User user) {
        UserNode node = UserNode.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole().name())
                .build();

        userNodeRepository.save(node);
    }

    public void deleteUserFromGraph(Long userId) {
        userNodeRepository.deleteById(userId);
    }
}