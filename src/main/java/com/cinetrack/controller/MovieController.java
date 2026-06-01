package com.cinetrack.controller;

import com.cinetrack.dto.MovieDto;
import com.cinetrack.dto.PagedResponse;
import com.cinetrack.service.MovieService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/movies")
@RequiredArgsConstructor
@Tag(name = "Movies", description = "Movie management endpoints")
public class MovieController {

    private final MovieService movieService;

    @GetMapping
    @Operation(summary = "Search/filter movies with pagination")
    public ResponseEntity<PagedResponse<MovieDto.MovieSummary>> searchMovies(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) List<Long> genreIds,
            @RequestParam(required = false) Integer yearFrom,
            @RequestParam(required = false) Integer yearTo,
            @RequestParam(required = false) Double minRating,
            @RequestParam(required = false) Integer minVotes,
            @RequestParam(defaultValue = "rating") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {

        MovieDto.MovieFilterRequest filter = MovieDto.MovieFilterRequest.builder()
                .query(query)
                .genreIds(genreIds)
                .yearFrom(yearFrom)
                .yearTo(yearTo)
                .minRating(minRating)
                .minVotes(minVotes)
                .sortBy(sortBy)
                .sortDir(sortDir)
                .page(page)
                .size(Math.min(size, 50))
                .build();

        return ResponseEntity.ok(movieService.searchMovies(filter, authentication));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get movie details by ID")
    public ResponseEntity<MovieDto.MovieDetail> getMovie(
            @PathVariable Long id,
            Authentication authentication) {
        return ResponseEntity.ok(movieService.getMovieDetail(id, authentication));
    }

    @GetMapping("/top-rated")
    @Operation(summary = "Get top rated movies")
    public ResponseEntity<List<MovieDto.MovieSummary>> getTopRated(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(movieService.getTopRated(Math.min(limit, 50)));
    }

    @GetMapping("/recently-added")
    @Operation(summary = "Get recently added movies")
    public ResponseEntity<List<MovieDto.MovieSummary>> getRecentlyAdded(
            @RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(movieService.getRecentlyAdded(Math.min(limit, 50)));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    @Operation(summary = "Create a new movie (admin/moderator only)")
    public ResponseEntity<MovieDto.MovieDetail> createMovie(
            @Valid @RequestBody MovieDto.CreateMovieRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(movieService.createMovie(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or hasRole('MODERATOR')")
    @Operation(summary = "Update movie (admin/moderator only)")
    public ResponseEntity<MovieDto.MovieDetail> updateMovie(
            @PathVariable Long id,
            @Valid @RequestBody MovieDto.UpdateMovieRequest request) {
        return ResponseEntity.ok(movieService.updateMovie(id, request));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete movie (admin only)")
    public ResponseEntity<Void> deleteMovie(@PathVariable Long id) {
        movieService.deleteMovie(id);
        return ResponseEntity.noContent().build();
    }
}