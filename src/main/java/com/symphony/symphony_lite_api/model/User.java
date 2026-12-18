package com.symphony.symphony_lite_api.model;

import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    @Column(length = 100)
    private String city;

    @Column(length = 500)
    private String bio;

    @ElementCollection
    @CollectionTable(name = "user_instruments", joinColumns = @JoinColumn(name = "user_id"))
    @Builder.Default
    private List<InstrumentSkill> instruments = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "user_genres", joinColumns = @JoinColumn(name = "user_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "genre", nullable = false)
    @Builder.Default
    private Set<Genre> genres = new HashSet<>();

    @ManyToMany(mappedBy = "users")
    private Set<Space> spaces;

    public void replaceProfile(String city, String bio, Collection<InstrumentSkill> instruments, Collection<Genre> genres) {
        this.city = city;
        this.bio = bio;
        this.instruments.clear();
        this.instruments.addAll(instruments);
        this.genres.clear();
        this.genres.addAll(genres);
    }

    public Optional<SkillLevel> levelOf(Instrument instrument) {
        return instruments.stream()
                .filter(skill -> skill.instrument() == instrument)
                .map(InstrumentSkill::level)
                .findFirst();
    }

    public long genresInCommonWith(Set<Genre> other) {
        Set<Genre> common = genres.isEmpty() ? EnumSet.noneOf(Genre.class) : EnumSet.copyOf(genres);
        common.retainAll(other);
        return common.size();
    }

    @Override
    public boolean equals(Object other) {
        // Getters, not fields: either side can be a lazy Hibernate proxy whose fields are empty.
        return this == other || other instanceof User user && getId() != null && getId().equals(user.getId());
    }

    @Override
    public int hashCode() {
        return User.class.hashCode();
    }
}
