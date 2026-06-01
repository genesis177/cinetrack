package com.cinetrack.service;

import com.cinetrack.dto.PagedResponse;
import com.cinetrack.dto.WatchlistDto;
import com.cinetrack.entity.Movie;
import com.cinetrack.entity.User;
import com.cinetrack.entity.WatchlistEntry;
import com.cinetrack.exception.ConflictException;
import com.cinetrack.exception.ResourceNotFoundException;
import com.cinetrack.exception.UnauthorizedException;
import com.cinetrack.repository.MovieRepository;
import com.cinetrack.repository.UserRepository;
import com.cinetrack.repository.WatchlistEntryRepository;
import com.cinetrack.security.UserPrincipal;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class WatchlistService {

    private final WatchlistEntryRepository watchlistEntryRepository;
    private final UserRepository userRepository;
    private final MovieRepository movieRepository;
    private final MovieService movieService;

    @Transactional(readOnly = true)
    public PagedResponse<WatchlistDto.WatchlistEntrySummary> getUserWatchlist(
            Long userId, String status, int page, int size, Authentication auth) {

        var pageable = PageRequest.of(page, size);

        var entries = status != null
                ? watchlistEntryRepository.findByUserIdAndStatusOrderByUpdatedAtDesc(
                userId, WatchlistEntry.WatchStatus.valueOf(status), pageable)
                : watchlistEntryRepository.findByUserIdOrderByUpdatedAtDesc(userId, pageable);

        return PagedResponse.of(entries.map(this::toWatchlistEntrySummary));
    }

    @Transactional
    public WatchlistDto.WatchlistEntrySummary addToWatchlist(
            WatchlistDto.AddToWatchlistRequest request, Authentication auth) {

        Long userId = requireUser(auth);

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Movie movie = movieRepository.findById(request.getMovieId())
                .orElseThrow(() -> new ResourceNotFoundException("Movie", "id", request.getMovieId()));

        if (watchlistEntryRepository.existsByUserIdAndMovieId(userId, movie.getId())) {
            throw new ConflictException("Movie is already in your watchlist");
        }

        WatchlistEntry entry = WatchlistEntry.builder()
                .user(user)
                .movie(movie)
                .status(request.getStatus())
                .watchedDate(request.getWatchedDate())
                .personalNote(request.getPersonalNote())
                .isFavorite(request.isFavorite())
                .build();

        entry = watchlistEntryRepository.save(entry);
        return toWatchlistEntrySummary(entry);
    }

    @Transactional
    public WatchlistDto.WatchlistEntrySummary updateWatchlistEntry(
            Long entryId, WatchlistDto.UpdateWatchlistRequest request, Authentication auth) {

        Long userId = requireUser(auth);

        WatchlistEntry entry = watchlistEntryRepository.findById(entryId)
                .orElseThrow(() -> new ResourceNotFoundException("WatchlistEntry", "id", entryId));

        if (!entry.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You can only update your own watchlist");
        }

        if (request.getStatus() != null) entry.setStatus(request.getStatus());
        if (request.getWatchedDate() != null) entry.setWatchedDate(request.getWatchedDate());
        if (request.getPersonalNote() != null) entry.setPersonalNote(request.getPersonalNote());
        if (request.getIsFavorite() != null) entry.setFavorite(request.getIsFavorite());
        if (request.getReWatchCount() != null) entry.setReWatchCount(request.getReWatchCount());

        return toWatchlistEntrySummary(watchlistEntryRepository.save(entry));
    }

    @Transactional
    public void removeFromWatchlist(Long entryId, Authentication auth) {

        Long userId = requireUser(auth);

        WatchlistEntry entry = watchlistEntryRepository.findById(entryId)
                .orElseThrow(() -> new ResourceNotFoundException("WatchlistEntry", "id", entryId));

        if (!entry.getUser().getId().equals(userId)) {
            throw new UnauthorizedException("You can only modify your own watchlist");
        }

        watchlistEntryRepository.delete(entry);
    }

    @Transactional(readOnly = true)
    public List<WatchlistDto.WatchlistEntrySummary> getFavorites(Authentication auth) {

        Long userId = requireUser(auth);

        return watchlistEntryRepository.findByUserIdAndIsFavoriteTrue(userId)
                .stream()
                .map(this::toWatchlistEntrySummary)
                .collect(Collectors.toList());
    }

    private WatchlistDto.WatchlistEntrySummary toWatchlistEntrySummary(WatchlistEntry entry) {
        return WatchlistDto.WatchlistEntrySummary.builder()
                .id(entry.getId())
                .movie(movieService.toMovieSummary(entry.getMovie(), entry.getUser().getId()))
                .status(entry.getStatus())
                .watchedDate(entry.getWatchedDate())
                .personalNote(entry.getPersonalNote())
                .isFavorite(entry.isFavorite())
                .reWatchCount(entry.getReWatchCount())
                .createdAt(entry.getCreatedAt())
                .updatedAt(entry.getUpdatedAt())
                .build();
    }

    private Long requireUser(Authentication auth) {
        if (auth == null || !(auth.getPrincipal() instanceof UserPrincipal up)) {
            throw new UnauthorizedException("Authentication required");
        }
        return up.getId();
    }
}