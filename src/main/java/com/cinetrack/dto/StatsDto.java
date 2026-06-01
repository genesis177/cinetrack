package com.cinetrack.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class StatsDto {
    private long totalMovies;
    private long totalUsers;
    private long totalReviews;
    private long totalWatchlistEntries;
    private List<MovieDto.MovieSummary> topRatedMovies;
    private List<GenreDto> topGenres;
    private Map<Integer, Long> moviesByYear;
}