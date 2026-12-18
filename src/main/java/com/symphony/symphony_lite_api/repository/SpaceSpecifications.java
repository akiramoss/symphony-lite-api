package com.symphony.symphony_lite_api.repository;

import com.symphony.symphony_lite_api.model.Genre;
import com.symphony.symphony_lite_api.model.Instrument;
import com.symphony.symphony_lite_api.model.Space;
import com.symphony.symphony_lite_api.model.SpaceType;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

/** Search filters of spaces; each one is only added when the request carries it. */
public final class SpaceSpecifications {

    private SpaceSpecifications() {
    }

    public static Specification<Space> matching(SpaceType type, Genre genre, Instrument instrument, String city) {
        Specification<Space> specification = Specification.unrestricted();
        if (type != null) {
            specification = specification.and((root, query, cb) -> cb.equal(root.get("type"), type));
        }
        if (genre != null) {
            specification = specification.and((root, query, cb) -> cb.isMember(genre, root.get("genres")));
        }
        if (instrument != null) {
            specification = specification.and((root, query, cb) -> {
                query.distinct(true);
                return cb.equal(root.join("openPositions").get("instrument"), instrument);
            });
        }
        if (city != null && !city.isBlank()) {
            String normalized = city.trim().toLowerCase(Locale.ROOT);
            specification = specification.and((root, query, cb) -> cb.equal(cb.lower(root.get("city")), normalized));
        }
        return specification;
    }
}
