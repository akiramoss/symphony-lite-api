package com.symphony.symphony_lite_api.service;

import com.symphony.symphony_lite_api.dto.PageResponse;
import com.symphony.symphony_lite_api.dto.PositionRequest;
import com.symphony.symphony_lite_api.dto.SpaceRequest;
import com.symphony.symphony_lite_api.dto.SpaceResponse;
import com.symphony.symphony_lite_api.exception.ConflictException;
import com.symphony.symphony_lite_api.exception.ForbiddenException;
import com.symphony.symphony_lite_api.exception.NotFoundException;
import com.symphony.symphony_lite_api.model.Genre;
import com.symphony.symphony_lite_api.model.Instrument;
import com.symphony.symphony_lite_api.model.InteractionType;
import com.symphony.symphony_lite_api.model.InstrumentSkill;
import com.symphony.symphony_lite_api.model.OpenPosition;
import com.symphony.symphony_lite_api.model.Space;
import com.symphony.symphony_lite_api.model.SpaceType;
import com.symphony.symphony_lite_api.model.User;
import com.symphony.symphony_lite_api.projection.SpaceAnalyticsProjection;
import com.symphony.symphony_lite_api.repository.AnalyticsRepository;
import com.symphony.symphony_lite_api.repository.SpaceRepository;
import com.symphony.symphony_lite_api.repository.SpaceSpecifications;
import com.symphony.symphony_lite_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class SpaceService {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Order.desc("createdAt"), Sort.Order.desc("id"));

    private final SpaceRepository spaceRepository;
    private final UserRepository userRepository;
    private final AnalyticsRepository analyticsRepository;

    private final InteractionService interactionService;
    private final Clock clock;

    @Transactional
    public SpaceResponse createSpace(SpaceRequest request, Long ownerId) {
        User owner = findUser(ownerId);
        Space space = Space.builder()
                .name(request.name())
                .description(request.description())
                .type(request.type())
                .city(request.city() == null || request.city().isBlank() ? null : request.city().trim())
                .owner(owner)
                .createdAt(clock.instant())
                .build();
        space.getGenres().addAll(request.genresOrEmpty());
        request.openPositionsOrEmpty().forEach(position -> space.getOpenPositions().add(position.toPosition()));
        space.getUsers().add(owner);

        return SpaceResponse.from(spaceRepository.saveAndFlush(space));
    }

    @Transactional(readOnly = true)
    public SpaceResponse getSpace(Long spaceId) {
        return SpaceResponse.from(findSpace(spaceId));
    }

    @Transactional(readOnly = true)
    public PageResponse<SpaceResponse> searchSpaces(SpaceType type, Genre genre, Instrument instrument, String city,
                                                    int page, int size) {
        return PageResponse.from(
                spaceRepository.findAll(SpaceSpecifications.matching(type, genre, instrument, city),
                        PageRequest.of(page, size, NEWEST_FIRST)),
                SpaceResponse::from);
    }

    @Transactional
    public SpaceResponse joinSpace(Long spaceId, Long userId) {
        Space space = findSpace(spaceId);
        User user = findUser(userId);

        if (space.hasMember(user)) {
            throw new ConflictException("User " + userId + " already joined space " + spaceId);
        }

        space.getUsers().add(user);
        interactionService.trackInteraction(userId, spaceId, InteractionType.JOIN);

        return SpaceResponse.from(space);
    }

    @Transactional
    public SpaceResponse leaveSpace(Long spaceId, Long userId) {
        Space space = findSpace(spaceId);
        User user = findUser(userId);

        if (space.isOwnedBy(user)) {
            throw new ConflictException("The owner cannot leave space " + spaceId);
        }
        if (!space.hasMember(user)) {
            throw new ConflictException("User " + userId + " is not a member of space " + spaceId);
        }

        space.getUsers().remove(user);
        interactionService.trackInteraction(userId, spaceId, InteractionType.LEAVE);

        return SpaceResponse.from(space);
    }

    @Transactional
    public SpaceResponse addPosition(Long spaceId, PositionRequest request, Long userId) {
        Space space = findOwnedSpace(spaceId, userId);
        space.getOpenPositions().add(request.toPosition());
        return SpaceResponse.from(spaceRepository.saveAndFlush(space));
    }

    @Transactional
    public SpaceResponse closePosition(Long spaceId, Long positionId, Long userId) {
        Space space = findOwnedSpace(spaceId, userId);
        OpenPosition position = space.findPosition(positionId)
                .orElseThrow(() -> new NotFoundException("Position " + positionId + " not found in space " + spaceId));
        space.getOpenPositions().remove(position);
        return SpaceResponse.from(space);
    }

    @Transactional(readOnly = true)
    public List<SpaceResponse> getRecommendedSpaces(Long userId) {
        User musician = findUser(userId);
        List<Instrument> instruments = musician.getInstruments().stream().map(InstrumentSkill::instrument).toList();
        if (instruments.isEmpty()) {
            return List.of();
        }

        Comparator<Space> byGenresInCommon = Comparator.comparingLong(
                space -> -musician.genresInCommonWith(space.getGenres()));
        return spaceRepository.findWithOpenPositionFor(instruments).stream()
                .filter(space -> !space.hasMember(musician) && space.hasPositionFor(musician))
                .sorted(byGenresInCommon
                        .thenComparing(Space::getCreatedAt, Comparator.reverseOrder())
                        .thenComparing(Space::getId, Comparator.reverseOrder()))
                .map(SpaceResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SpaceResponse> getTopSpaces() {
        return inRankingOrder(analyticsRepository.findTopSpaces());
    }

    @Transactional(readOnly = true)
    public List<SpaceResponse> getTrendingSpaces(int hours) {
        LocalDateTime since = LocalDateTime.now(clock).minusHours(hours);
        return inRankingOrder(analyticsRepository.findTrendingSpaces(since));
    }

    private List<SpaceResponse> inRankingOrder(List<SpaceAnalyticsProjection> ranking) {
        List<Long> ids = ranking.stream().map(SpaceAnalyticsProjection::getSpaceId).toList();
        Map<Long, Space> spaces = spaceRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Space::getId, Function.identity()));
        return ids.stream().map(spaces::get).map(SpaceResponse::from).toList();
    }

    private Space findOwnedSpace(Long spaceId, Long userId) {
        Space space = findSpace(spaceId);
        if (!space.isOwnedBy(findUser(userId))) {
            throw new ForbiddenException("Only the owner can change space " + spaceId);
        }
        return space;
    }

    private Space findSpace(Long spaceId) {
        return spaceRepository.findById(spaceId)
                .orElseThrow(() -> new NotFoundException("Space " + spaceId + " not found"));
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));
    }
}
