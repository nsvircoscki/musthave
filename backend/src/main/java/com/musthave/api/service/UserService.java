package com.musthave.api.service;

import com.musthave.api.dto.UpdateProfileRequest;
import com.musthave.api.dto.UserResponse;
import com.musthave.api.entity.User;
import com.musthave.api.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Transactional(readOnly = true)
    public UserResponse getProfile(Long userId) {
        return UserResponse.from(find(userId));
    }

    @Transactional
    public UserResponse updateProfile(Long userId, UpdateProfileRequest request) {
        User user = find(userId);
        String username = request.username().trim();

        boolean nameChanged = !username.equals(user.getUsername());
        if (nameChanged && userRepository.existsByUsername(username)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Esse nome de usuário já está em uso");
        }

        user.updateProfile(username, request.birthDate());
        return UserResponse.from(user);
    }

    @Transactional
    public void delete(Long userId) {
        userRepository.delete(find(userId));
    }

    private User find(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Usuário não encontrado"));
    }
}
