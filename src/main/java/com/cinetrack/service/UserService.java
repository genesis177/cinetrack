package com.cinetrack.service;

import com.cinetrack.dto.PagedResponse;
import com.cinetrack.dto.UserDto;
import com.cinetrack.entity.User;
import com.cinetrack.entity.WatchlistEntry;
import com.cinetrack.exception.BadRequestException;
import com.cinetrack.exception.ResourceNotFoundException;
import com.cinetrack.exception.UnauthorizedException;
import com.cinetrack.repository.ReviewRepository;
import com.cinetrack.repository.UserRepository;
import com.cinetrack.repository.WatchlistEntryRepository;
import com.cinetrack.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final WatchlistEntryRepository watchlistEntryRepository;
    private final ReviewRepository reviewRepository;
    private final PasswordEncoder passwordEncoder;
    private final GenreService genreService;

    @Transactional(readOnly = true)
    public UserDto.UserProfile getProfile(Long userId, Authentication auth) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        return buildUserProfile(user);
    }

    @Transactional(readOnly = true)
    public UserDto.UserProfile getMyProfile(Authentication auth) {
        Long userId = extractUserId(auth);
        return getProfile(userId, auth);
    }

    @Transactional
    public UserDto.UserProfile updateProfile(UserDto.UpdateProfileRequest request, Authentication auth) {
        Long userId = extractUserId(auth);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (request.getDisplayName() != null) user.setDisplayName(request.getDisplayName());
        if (request.getBio() != null) user.setBio(request.getBio());
        if (request.getAvatarUrl() != null) user.setAvatarUrl(request.getAvatarUrl());

        user = userRepository.save(user);
        log.info("User {} updated profile", userId);
        return buildUserProfile(user);
    }

    @Transactional
    public void changePassword(UserDto.ChangePasswordRequest request, Authentication auth) {
        Long userId = extractUserId(auth);
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
            throw new BadRequestException("Current password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        log.info("User {} changed password", userId);
    }

    @Transactional(readOnly = true)
    public PagedResponse<UserDto.UserSummary> searchUsers(String query, int page, int size) {
        var result = userRepository.searchUsers(query, PageRequest.of(page, size));
        return PagedResponse.of(result.map(this::toUserSummary));
    }

    private UserDto.UserProfile buildUserProfile(User user) {
        List<Object[]> watchlistStats = watchlistEntryRepository.countByStatusForUser(user.getId());
        Map<WatchlistEntry.WatchStatus, Long> statusMap = watchlistStats.stream()
                .collect(Collectors.toMap(
                        row -> (WatchlistEntry.WatchStatus) row[0],
                        row -> ((Number) row[1]).longValue()
                ));

        long completed = statusMap.getOrDefault(WatchlistEntry.WatchStatus.COMPLETED, 0L);
        long planToWatch = statusMap.getOrDefault(WatchlistEntry.WatchStatus.PLAN_TO_WATCH, 0L);
        long watching = statusMap.getOrDefault(WatchlistEntry.WatchStatus.WATCHING, 0L);
        long dropped = statusMap.getOrDefault(WatchlistEntry.WatchStatus.DROPPED, 0L);
        long total = statusMap.values().stream().mapToLong(Long::longValue).sum();

        Long watchTimeMinutes = watchlistEntryRepository.sumWatchTimeByUser(user.getId());
        long reviewCount = reviewRepository.countByUserId(user.getId());

        UserDto.UserStats stats = UserDto.UserStats.builder()
                .moviesWatched(completed).reviewsWritten(reviewCount).watchlistTotal(total)
                .totalWatchTimeMinutes(watchTimeMinutes).planToWatch(planToWatch)
                .watching(watching).dropped(dropped).build();

        return UserDto.UserProfile.builder()
                .id(user.getId()).username(user.getUsername()).email(user.getEmail())
                .displayName(user.getDisplayName()).bio(user.getBio())
                .avatarUrl(user.getAvatarUrl()).role(user.getRole()).enabled(user.isEnabled())
                .createdAt(user.getCreatedAt()).updatedAt(user.getUpdatedAt())
                .stats(stats)
                .favoriteGenres(user.getFavoriteGenres().stream()
                        .map(g -> genreService.toGenreDto(g)).collect(Collectors.toList()))
                .build();
    }

    private UserDto.UserSummary toUserSummary(User user) {
        return UserDto.UserSummary.builder()
                .id(user.getId()).username(user.getUsername()).displayName(user.getDisplayName())
                .avatarUrl(user.getAvatarUrl()).role(user.getRole()).createdAt(user.getCreatedAt()).build();
    }

    private Long extractUserId(Authentication auth) {
        if (auth != null && auth.getPrincipal() instanceof UserPrincipal up) {
            return up.getId();
        }
        throw new UnauthorizedException("Authentication required");
    }
}