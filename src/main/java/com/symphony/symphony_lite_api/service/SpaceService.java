package com.symphony.symphony_lite_api.service;

import com.symphony.symphony_lite_api.dto.CreateSpaceRequest;
import com.symphony.symphony_lite_api.dto.SpaceResponse;
import com.symphony.symphony_lite_api.exception.ConflictException;
import com.symphony.symphony_lite_api.exception.NotFoundException;
import com.symphony.symphony_lite_api.model.InteractionType;
import com.symphony.symphony_lite_api.model.Space;
import com.symphony.symphony_lite_api.model.User;
import com.symphony.symphony_lite_api.repository.AnalyticsRepository;
import com.symphony.symphony_lite_api.repository.SpaceRepository;
import com.symphony.symphony_lite_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SpaceService {

    private final SpaceRepository spaceRepository;
    private final UserRepository userRepository;
    private final AnalyticsRepository analyticsRepository;

    private final InteractionService interactionService;
    private final Clock clock;

    public SpaceResponse createSpace(CreateSpaceRequest request) {

        Space space = Space.builder()
                .name(request.getName())
                .description(request.getDescription())
                .build();

        Space saved = spaceRepository.save(space);

        return SpaceResponse.builder()
                .id(saved.getId())
                .name(saved.getName())
                .description(saved.getDescription())
                .build();
    }

    @Transactional
    public SpaceResponse joinSpace(Long spaceId, Long userId) {

        Space space = spaceRepository.findById(spaceId)
                .orElseThrow(() -> new NotFoundException("Space " + spaceId + " not found"));

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));

        boolean alreadyJoined = space.getUsers().stream()
                .anyMatch(u -> u.getId().equals(userId));

        if (alreadyJoined) {
            throw new ConflictException("User " + userId + " already joined space " + spaceId);
        }

        space.getUsers().add(user);

        interactionService.trackInteraction(userId, spaceId, InteractionType.JOIN);

        spaceRepository.save(space);

        return SpaceResponse.builder()
                .id(space.getId())
                .name(space.getName())
                .description(space.getDescription())
                .build();
    }

    public List<SpaceResponse> getTopSpaces() {

        return analyticsRepository.findTopSpaces()
                .stream()
                .map(result -> SpaceResponse.builder()
                        .id(result.getSpaceId())
                        .name(result.getName())
                        .description(result.getDescription())
                        .build())
                .toList();
    }

    public List<SpaceResponse> getTrendingSpaces(int hours) {

        LocalDateTime since = LocalDateTime.now(clock).minusHours(hours);

        return analyticsRepository.findTrendingSpaces(since)
                .stream()
                .map(result -> SpaceResponse.builder()
                        .id(result.getSpaceId())
                        .name(result.getName())
                        .description(result.getDescription())
                        .build())
                .toList();
    }
}
