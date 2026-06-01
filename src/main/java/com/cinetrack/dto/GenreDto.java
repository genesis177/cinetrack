package com.cinetrack.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class GenreDto {
    private Long id;
    private String name;
    private String nameRu;
    private String emoji;
    private String color;
    private Long movieCount;

    @Data @NoArgsConstructor @AllArgsConstructor
    public static class CreateGenreRequest {
        @NotBlank @Size(max = 50)
        private String name;

        @Size(max = 100)
        private String nameRu;

        @Size(max = 10)
        private String emoji;

        @Size(max = 7)
        private String color;
    }
}