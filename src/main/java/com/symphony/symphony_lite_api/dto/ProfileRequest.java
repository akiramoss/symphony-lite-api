package com.symphony.symphony_lite_api.dto;

import com.symphony.symphony_lite_api.model.Genre;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Set;

/** Whole profile: an absent list leaves the profile without instruments or genres. */
public record ProfileRequest(
        @Size(max = 100) String city,
        @Size(max = 500) String bio,
        @Valid List<@NotNull InstrumentSkillDto> instruments,
        Set<@NotNull Genre> genres) {

    public List<InstrumentSkillDto> instrumentsOrEmpty() {
        return instruments == null ? List.of() : instruments;
    }

    public Set<Genre> genresOrEmpty() {
        return genres == null ? Set.of() : genres;
    }
}
