package com.cinetrack.dto;

import com.cinetrack.entity.User;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

public class UserDto {

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UserSummary {
        private Long id;
        private String username;
        private String displayName;
        private String avatarUrl;
        private User.Role role;
        private LocalDateTime createdAt;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UserProfile {
        private Long id;
        private String username;
        private String email;
        private String displayName;
        private String bio;
        private String avatarUrl;
        private User.Role role;
        private boolean enabled;
        private LocalDateTime createdAt;
        private LocalDateTime updatedAt;
        private UserStats stats;
        private List<GenreDto> favoriteGenres;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    @Builder
    public static class UserStats {
        private long moviesWatched;
        private long reviewsWritten;
        private long watchlistTotal;
        private Long totalWatchTimeMinutes;
        private long planToWatch;
        private long watching;
        private long dropped;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class UpdateProfileRequest {
        @Size(max = 100)
        private String displayName;

        @Size(max = 500)
        private String bio;

        @Size(max = 255)
        private String avatarUrl;
    }

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class ChangePasswordRequest {
        @NotBlank
        private String currentPassword;

        @NotBlank
        @Size(min = 6, max = 100)
        private String newPassword;
    }
}