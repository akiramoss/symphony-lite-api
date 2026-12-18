package com.symphony.symphony_lite_api.dto;

import com.symphony.symphony_lite_api.model.Genre;
import com.symphony.symphony_lite_api.model.User;

import java.util.List;

/** The authenticated user, with their email. */
public record UserResponse(Long id, String username, String email, String city, String bio,
                           List<InstrumentSkillDto> instruments, List<Genre> genres) {

    public static UserResponse from(User user) {
        return new UserResponse(user.getId(), user.getUsername(), user.getEmail(), user.getCity(), user.getBio(),
                user.getInstruments().stream().map(InstrumentSkillDto::from).toList(),
                user.getGenres().stream().sorted().toList());
    }
}
