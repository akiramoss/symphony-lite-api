package com.symphony.symphony_lite_api.model;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Entity
@Table(name = "spaces")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Space {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 1000)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SpaceType type;

    @Column(length = 100)
    private String city;

    @ElementCollection
    @CollectionTable(name = "space_genres", joinColumns = @JoinColumn(name = "space_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "genre", nullable = false)
    @Builder.Default
    private Set<Genre> genres = new HashSet<>();

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private User owner;

    @Column(nullable = false)
    private Instant createdAt;

    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "space_id", nullable = false)
    @OrderBy("id")
    @Builder.Default
    private List<OpenPosition> openPositions = new ArrayList<>();

    @ManyToMany
    @JoinTable(
            name = "user_space",
            joinColumns = @JoinColumn(name = "space_id"),
            inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    @Builder.Default
    private Set<User> users = new HashSet<>();

    public boolean isOwnedBy(User user) {
        return owner.equals(user);
    }

    public boolean hasMember(User user) {
        return users.contains(user);
    }

    public Optional<OpenPosition> findPosition(Long positionId) {
        return openPositions.stream().filter(position -> position.getId().equals(positionId)).findFirst();
    }

    @Override
    public boolean equals(Object other) {
        // Getters, not fields: either side can be a lazy Hibernate proxy whose fields are empty.
        return this == other || other instanceof Space space && getId() != null && getId().equals(space.getId());
    }

    @Override
    public int hashCode() {
        return Space.class.hashCode();
    }

    /** Some open position takes this musician with the level they have in its instrument. */
    public boolean hasPositionFor(User musician) {
        return openPositions.stream().anyMatch(position -> musician.levelOf(position.getInstrument())
                .map(position::acceptsLevel)
                .orElse(false));
    }
}
