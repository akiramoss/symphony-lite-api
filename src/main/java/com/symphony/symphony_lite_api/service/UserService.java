package com.symphony.symphony_lite_api.service;

import com.symphony.symphony_lite_api.dto.UserResponse;
import com.symphony.symphony_lite_api.exception.NotFoundException;
import com.symphony.symphony_lite_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    public UserResponse getUser(Long userId) {
        return userRepository.findById(userId)
                .map(UserResponse::from)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));
    }
}
