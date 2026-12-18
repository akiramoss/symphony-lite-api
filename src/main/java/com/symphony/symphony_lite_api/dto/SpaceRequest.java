package com.symphony.symphony_lite_api.dto;

import com.symphony.symphony_lite_api.model.Genre;
import com.symphony.symphony_lite_api.model.SpaceType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;
import java.util.Set;

public record SpaceRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Size(max = 1000) String description,
        @NotNull SpaceType type,
        @Size(max = 100) String city,
        Set<@NotNull Genre> genres,
        @Valid List<@NotNull PositionRequest> openPositions) {

    public Set<Genre> genresOrEmpty() {
        return genres == null ? Set.of() : genres;
    }

    public List<PositionRequest> openPositionsOrEmpty() {
        return openPositions == null ? List.of() : openPositions;
    }
}
