package com.symphony.symphony_lite_api.controller;

import com.symphony.symphony_lite_api.dto.UserResponse;
import com.symphony.symphony_lite_api.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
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
}
