package com.symphony.symphony_lite_api.dto;

import com.symphony.symphony_lite_api.model.Genre;
import com.symphony.symphony_lite_api.model.Instrument;
import com.symphony.symphony_lite_api.model.SkillLevel;
import com.symphony.symphony_lite_api.model.SpaceType;

import java.util.List;

public record CatalogResponse(List<Instrument> instruments, List<SkillLevel> levels, List<Genre> genres,
                              List<SpaceType> spaceTypes) {

    public static CatalogResponse all() {
        return new CatalogResponse(List.of(Instrument.values()), List.of(SkillLevel.values()),
                List.of(Genre.values()), List.of(SpaceType.values()));
    }
}
