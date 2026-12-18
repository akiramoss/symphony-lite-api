package com.symphony.symphony_lite_api.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "open_positions")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OpenPosition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Instrument instrument;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SkillLevel minLevel;

    public OpenPosition(Instrument instrument, SkillLevel minLevel) {
        this.instrument = instrument;
        this.minLevel = minLevel;
    }

    @Override
    public boolean equals(Object other) {
        return this == other
                || other instanceof OpenPosition position && getId() != null && getId().equals(position.getId());
    }

    @Override
    public int hashCode() {
        return OpenPosition.class.hashCode();
    }

    /** A musician with this skill can take the position. */
    public boolean acceptsLevel(SkillLevel level) {
        return level.compareTo(minLevel) >= 0;
    }
}
