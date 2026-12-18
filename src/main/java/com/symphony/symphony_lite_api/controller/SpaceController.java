package com.symphony.symphony_lite_api.controller;

import com.symphony.symphony_lite_api.dto.PageResponse;
import com.symphony.symphony_lite_api.dto.PositionRequest;
import com.symphony.symphony_lite_api.dto.SpaceRequest;
import com.symphony.symphony_lite_api.dto.SpaceResponse;
import com.symphony.symphony_lite_api.model.Genre;
import com.symphony.symphony_lite_api.model.Instrument;
import com.symphony.symphony_lite_api.model.SpaceType;
import com.symphony.symphony_lite_api.service.SpaceService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/spaces")
@RequiredArgsConstructor
public class SpaceController {

    private final SpaceService spaceService;

    @PostMapping
    public SpaceResponse createSpace(@RequestBody @Valid SpaceRequest request, @CurrentUserId Long userId) {
        return spaceService.createSpace(request, userId);
    }

    @GetMapping
    public PageResponse<SpaceResponse> searchSpaces(
            @RequestParam(required = false) SpaceType type,
            @RequestParam(required = false) Genre genre,
            @RequestParam(required = false) Instrument instrument,
            @RequestParam(required = false) String city,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(50) int size) {
        return spaceService.searchSpaces(type, genre, instrument, city, page, size);
    }

    @GetMapping("/{spaceId}")
    public SpaceResponse getSpace(@PathVariable Long spaceId) {
        return spaceService.getSpace(spaceId);
    }

    @PostMapping("/{spaceId}/join")
    public SpaceResponse joinSpace(@PathVariable Long spaceId, @CurrentUserId Long userId) {
        return spaceService.joinSpace(spaceId, userId);
    }

    @PostMapping("/{spaceId}/leave")
    public SpaceResponse leaveSpace(@PathVariable Long spaceId, @CurrentUserId Long userId) {
        return spaceService.leaveSpace(spaceId, userId);
    }

    @PostMapping("/{spaceId}/positions")
    public SpaceResponse addPosition(@PathVariable Long spaceId, @RequestBody @Valid PositionRequest request,
                                     @CurrentUserId Long userId) {
        return spaceService.addPosition(spaceId, request, userId);
    }

    @DeleteMapping("/{spaceId}/positions/{positionId}")
    public SpaceResponse closePosition(@PathVariable Long spaceId, @PathVariable Long positionId,
                                       @CurrentUserId Long userId) {
        return spaceService.closePosition(spaceId, positionId, userId);
    }

    @GetMapping("/recommended")
    public List<SpaceResponse> getRecommendedSpaces(@CurrentUserId Long userId) {
        return spaceService.getRecommendedSpaces(userId);
    }

    @GetMapping("/top")
    public List<SpaceResponse> getTopSpaces() {
        return spaceService.getTopSpaces();
    }

    @GetMapping("/trending")
    public List<SpaceResponse> getTrendingSpaces(@RequestParam @Min(1) @Max(720) int hours) {
        return spaceService.getTrendingSpaces(hours);
    }
}
