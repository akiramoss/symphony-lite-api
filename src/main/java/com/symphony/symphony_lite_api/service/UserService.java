package com.symphony.symphony_lite_api.service;

import com.symphony.symphony_lite_api.dto.InstrumentSkillDto;
import com.symphony.symphony_lite_api.dto.MusicianResponse;
import com.symphony.symphony_lite_api.dto.ProfileRequest;
import com.symphony.symphony_lite_api.dto.UserResponse;
import com.symphony.symphony_lite_api.exception.InvalidFieldException;
import com.symphony.symphony_lite_api.exception.NotFoundException;
import com.symphony.symphony_lite_api.model.User;
import com.symphony.symphony_lite_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional(readOnly = true)
    public UserResponse getUser(Long userId) {
        return UserResponse.from(findUser(userId));
    }

    @Transactional(readOnly = true)
    public MusicianResponse getMusician(Long userId) {
        return MusicianResponse.from(findUser(userId));
    }

    @Transactional
    public UserResponse replaceProfile(Long userId, ProfileRequest request) {
        List<InstrumentSkillDto> instruments = request.instrumentsOrEmpty();
        long distinctInstruments = instruments.stream().map(InstrumentSkillDto::instrument).distinct().count();
        if (distinctInstruments < instruments.size()) {
            throw new InvalidFieldException("instruments", "must not repeat an instrument");
        }

        User user = findUser(userId);
        user.replaceProfile(request.city(), request.bio(),
                instruments.stream().map(InstrumentSkillDto::toSkill).toList(), request.genresOrEmpty());
        return UserResponse.from(user);
    }

    private User findUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NotFoundException("User " + userId + " not found"));
    }
}
