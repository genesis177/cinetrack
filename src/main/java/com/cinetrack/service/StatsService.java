package com.cinetrack.service;

import com.cinetrack.dto.GenreDto;
import com.cinetrack.dto.MovieDto;
import com.cinetrack.dto.StatsDto;
import com.cinetrack.entity.Genre;
import com.cinetrack.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatsService {

    private final MovieRepository movieRepository;
    private final UserRepository userRepository;
    private final ReviewRepository reviewRepository;
    private final WatchlistEntryRepository watchlistEntryRepository;
    private final GenreService genreService;
    private final MovieService movieService;

    @Cacheable("platformStats")
    @Transactional(readOnly = true)
    public StatsDto getPlatformStats() {
        List<MovieDto.MovieSummary> topRated = movieRepository.findTopRated(PageRequest.of(0, 10))
                .stream().map(m -> movieService.toMovieSummary(m, null)).collect(Collectors.toList());

        List<GenreDto> allGenres = genreService.getAllGenres();

        List<Object[]> yearData = movieRepository.countByYear();
        Map<Integer, Long> byYear = new LinkedHashMap<>();
        yearData.forEach(row -> byYear.put(((Number) row[0]).intValue(), ((Number) row[1]).longValue()));

        return StatsDto.builder()
                .totalMovies(movieRepository.countAllMovies())
                .totalUsers(userRepository.countActiveUsers())
                .totalReviews(reviewRepository.count())
                .totalWatchlistEntries(watchlistEntryRepository.count())
                .topRatedMovies(topRated)
                .topGenres(allGenres.stream().limit(6).collect(Collectors.toList()))
                .moviesByYear(byYear)
                .build();
    }
}