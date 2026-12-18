package com.symphony.symphony_lite_api.dto;

import com.symphony.symphony_lite_api.model.Genre;
import com.symphony.symphony_lite_api.model.User;

import java.util.List;

/** Another user's public profile: no email. */
public record MusicianResponse(Long id, String username, String city, String bio,
                               List<InstrumentSkillDto> instruments, List<Genre> genres) {

    public static MusicianResponse from(User user) {
        return new MusicianResponse(user.getId(), user.getUsername(), user.getCity(), user.getBio(),
                user.getInstruments().stream().map(InstrumentSkillDto::from).toList(),
                user.getGenres().stream().sorted().toList());
    }
}
