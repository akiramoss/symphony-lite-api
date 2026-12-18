package com.symphony.symphony_lite_api.dto;

import com.symphony.symphony_lite_api.model.Instrument;
import com.symphony.symphony_lite_api.model.OpenPosition;
import com.symphony.symphony_lite_api.model.SkillLevel;
import jakarta.validation.constraints.NotNull;

public record PositionRequest(@NotNull Instrument instrument, @NotNull SkillLevel minLevel) {

    public OpenPosition toPosition() {
        return new OpenPosition(instrument, minLevel);
    }
}
