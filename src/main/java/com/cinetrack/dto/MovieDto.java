package com.cinetrack.dto;

import com.cinetrack.entity.Movie;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

public class MovieDto {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class MovieSummary {
        private Long id;
        private String title;
        private String originalTitle;
        private String posterUrl;
        private Integer releaseYear;
        private Double averageRating;
        private Integer totalRatings;
        private Movie.MovieStatus status;
        private String director;
        private List<GenreDto> genres;
        private String userWatchStatus;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class MovieDetail {
        private Long id;
        private String title;
        private String originalTitle;
        private String overview;
        private String posterUrl;
        private String backdropUrl;
        private String trailerUrl;
        private Integer releaseYear;
        private LocalDate releaseDate;
        private Integer runtimeMinutes;
        private String language;
        private String country;
        private Double averageRating;
        private Integer totalRatings;
        private Integer totalReviews;
        private Movie.MovieStatus status;
        private String mpaaRating;
        private Long budget;
        private Long revenue;
        private String director;
        private LocalDateTime createdAt;
        private List<GenreDto> genres;
        private List<CastMemberDto> cast;
        private List<ReviewDto.ReviewSummary> topReviews;
        private RatingDistribution ratingDistribution;
        private String userWatchStatus;
        private ReviewDto.ReviewDetail userReview;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class RatingDistribution {
        private Long rating1;
        private Long rating2;
        private Long rating3;
        private Long rating4;
        private Long rating5;
        private Long rating6;
        private Long rating7;
        private Long rating8;
        private Long rating9;
        private Long rating10;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CreateMovieRequest {
        @NotBlank(message = "Title is required")
        @Size(max = 255)
        private String title;

        @Size(max = 255)
        private String originalTitle;

        @Size(max = 5000)
        private String overview;

        @Size(max = 500)
        private String posterUrl;

        @Size(max = 500)
        private String backdropUrl;

        @Size(max = 500)
        private String trailerUrl;

        @Min(1888)
        @Max(2100)
        private Integer releaseYear;

        private LocalDate releaseDate;

        @Min(1)
        @Max(600)
        private Integer runtimeMinutes;

        @Size(max = 10)
        private String language;

        @Size(max = 50)
        private String country;

        private Movie.MovieStatus status;

        @Size(max = 20)
        private String mpaaRating;

        private Long budget;
        private Long revenue;

        @Size(max = 100)
        private String director;

        private Set<Long> genreIds;
        private List<CastMemberDto.CreateCastMemberRequest> cast;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateMovieRequest {
        @Size(max = 255)
        private String title;

        @Size(max = 255)
        private String originalTitle;

        @Size(max = 5000)
        private String overview;

        @Size(max = 500)
        private String posterUrl;

        @Size(max = 500)
        private String backdropUrl;

        @Size(max = 500)
        private String trailerUrl;

        @Min(1888)
        @Max(2100)
        private Integer releaseYear;

        private LocalDate releaseDate;

        @Min(1)
        @Max(600)
        private Integer runtimeMinutes;

        @Size(max = 10)
        private String language;

        @Size(max = 50)
        private String country;

        private Movie.MovieStatus status;

        @Size(max = 20)
        private String mpaaRating;

        private Long budget;
        private Long revenue;

        @Size(max = 100)
        private String director;

        private Set<Long> genreIds;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class MovieFilterRequest {
        private String query;
        private List<Long> genreIds;
        private Integer yearFrom;
        private Integer yearTo;
        private Double minRating;
        private Integer minVotes;
        private String sortBy;
        private String sortDir;
        private int page;
        private int size;
    }
}