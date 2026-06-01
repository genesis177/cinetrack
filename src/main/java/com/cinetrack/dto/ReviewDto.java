package com.cinetrack.dto;

import com.cinetrack.entity.Review;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

public class ReviewDto {

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ReviewSummary {
        private Long id;
        private UserDto.UserSummary user;
        private Integer rating;
        private String title;
        private String contentPreview;
        private boolean containsSpoilers;
        private Integer likesCount;
        private Review.ReviewStatus status;
        private LocalDateTime createdAt;
    }

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class ReviewDetail {
        private Long id;
        private UserDto.UserSummary user;
        private MovieDto.MovieSummary movie;
        private Integer rating;
        private String title;
        private String content;
        private boolean containsSpoilers;
        private Integer likesCount;
        private boolean likedByCurrentUser;
        private Review.ReviewStatus status;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class CreateReviewRequest {
        @NotNull(message = "Movie ID is required")
        private Long movieId;

        @NotNull(message = "Rating is required")
        @Min(1) @Max(10)
        private Integer rating;

        @Size(max = 200)
        private String title;

        @Size(max = 5000)
        private String content;

        private boolean containsSpoilers;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class UpdateReviewRequest {
        @Min(1) @Max(10)
        private Integer rating;

        @Size(max = 200)
        private String title;

        @Size(max = 5000)
        private String content;

        private Boolean containsSpoilers;
    }
}