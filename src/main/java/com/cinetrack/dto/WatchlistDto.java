package com.cinetrack.dto;

import com.cinetrack.entity.WatchlistEntry;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class WatchlistDto {

    @Data @NoArgsConstructor @AllArgsConstructor @Builder
    public static class WatchlistEntrySummary {
        private Long id;
        private MovieDto.MovieSummary movie;
        private WatchlistEntry.WatchStatus status;
        private LocalDate watchedDate;
        private String personalNote;
        private boolean isFavorite;
        private Integer reWatchCount;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class AddToWatchlistRequest {
        @NotNull
        private Long movieId;

        @NotNull
        private WatchlistEntry.WatchStatus status;

        private LocalDate watchedDate;

        @Size(max = 500)
        private String personalNote;

        private boolean isFavorite;
    }

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class UpdateWatchlistRequest {
        private WatchlistEntry.WatchStatus status;
        private LocalDate watchedDate;

        @Size(max = 500)
        private String personalNote;

        private Boolean isFavorite;
        private Integer reWatchCount;
    }
}