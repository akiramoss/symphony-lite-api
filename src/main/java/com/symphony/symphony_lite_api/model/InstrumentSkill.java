package com.symphony.symphony_lite_api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;

@Embeddable
public record InstrumentSkill(
        @Enumerated(EnumType.STRING) @Column(nullable = false) Instrument instrument,
        @Enumerated(EnumType.STRING) @Column(nullable = false) SkillLevel level) {
}
