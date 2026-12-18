package com.symphony.symphony_lite_api.dto;

import com.symphony.symphony_lite_api.model.Instrument;
import com.symphony.symphony_lite_api.model.InstrumentSkill;
import com.symphony.symphony_lite_api.model.SkillLevel;
import jakarta.validation.constraints.NotNull;

public record InstrumentSkillDto(@NotNull Instrument instrument, @NotNull SkillLevel level) {

    static InstrumentSkillDto from(InstrumentSkill skill) {
        return new InstrumentSkillDto(skill.instrument(), skill.level());
    }

    public InstrumentSkill toSkill() {
        return new InstrumentSkill(instrument, level);
    }
}
