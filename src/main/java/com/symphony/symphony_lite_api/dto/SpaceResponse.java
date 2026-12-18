package com.symphony.symphony_lite_api.dto;

import com.symphony.symphony_lite_api.model.Genre;
import com.symphony.symphony_lite_api.model.Instrument;
import com.symphony.symphony_lite_api.model.OpenPosition;
import com.symphony.symphony_lite_api.model.SkillLevel;
import com.symphony.symphony_lite_api.model.Space;
import com.symphony.symphony_lite_api.model.SpaceType;
import com.symphony.symphony_lite_api.model.User;

import java.time.Instant;
import java.util.Comparator;
import java.util.List;

public record SpaceResponse(Long id, String name, String description, SpaceType type, String city,
                            List<Genre> genres, Member owner, List<Member> members,
                            List<Position> openPositions, Instant createdAt) {

    public record Member(Long id, String username) {
        static Member from(User user) {
            return new Member(user.getId(), user.getUsername());
        }
    }

    public record Position(Long id, Instrument instrument, SkillLevel minLevel) {
        static Position from(OpenPosition position) {
            return new Position(position.getId(), position.getInstrument(), position.getMinLevel());
        }
    }

    public static SpaceResponse from(Space space) {
        return new SpaceResponse(space.getId(), space.getName(), space.getDescription(), space.getType(),
                space.getCity(), space.getGenres().stream().sorted().toList(), Member.from(space.getOwner()),
                space.getUsers().stream().sorted(Comparator.comparing(User::getId)).map(Member::from).toList(),
                space.getOpenPositions().stream().map(Position::from).toList(), space.getCreatedAt());
    }
}
