package com.symphony.symphony_lite_api.controller;

import com.symphony.symphony_lite_api.dto.MusicianResponse;
import com.symphony.symphony_lite_api.dto.ProfileRequest;
import com.symphony.symphony_lite_api.dto.UserResponse;
import com.symphony.symphony_lite_api.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public UserResponse me(@CurrentUserId Long userId) {
        return userService.getUser(userId);
    }

    @PutMapping("/me/profile")
    public UserResponse replaceProfile(@RequestBody @Valid ProfileRequest request, @CurrentUserId Long userId) {
        return userService.replaceProfile(userId, request);
    }

    @GetMapping("/{userId}")
    public MusicianResponse getMusician(@PathVariable Long userId) {
        return userService.getMusician(userId);
    }
}
