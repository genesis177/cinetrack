package com.cinetrack.controller;

import com.cinetrack.dto.PagedResponse;
import com.cinetrack.dto.ReviewDto;
import com.cinetrack.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reviews")
@RequiredArgsConstructor
@Tag(name = "Reviews", description = "Movie review endpoints")
public class ReviewController {

    private final ReviewService reviewService;

    @GetMapping("/movie/{movieId}")
    @Operation(summary = "Get reviews for a movie")
    public ResponseEntity<PagedResponse<ReviewDto.ReviewSummary>> getReviewsForMovie(
            @PathVariable Long movieId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        return ResponseEntity.ok(
                reviewService.getReviewsForMovie(movieId, page, size, authentication)
        );
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get reviews by user")
    public ResponseEntity<PagedResponse<ReviewDto.ReviewDetail>> getReviewsByUser(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Authentication authentication) {
        return ResponseEntity.ok(
                reviewService.getReviewsByUser(userId, page, size, authentication)
        );
    }

    @PostMapping
    @Operation(summary = "Create a review")
    public ResponseEntity<ReviewDto.ReviewDetail> createReview(
            @Valid @RequestBody ReviewDto.CreateReviewRequest request,
            Authentication authentication) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(reviewService.createReview(request, authentication));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a review")
    public ResponseEntity<ReviewDto.ReviewDetail> updateReview(
            @PathVariable Long id,
            @Valid @RequestBody ReviewDto.UpdateReviewRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(
                reviewService.updateReview(id, request, authentication)
        );
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a review")
    public ResponseEntity<Void> deleteReview(
            @PathVariable Long id,
            Authentication authentication) {
        reviewService.deleteReview(id, authentication);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/like")
    @Operation(summary = "Toggle like on a review")
    public ResponseEntity<ReviewDto.ReviewDetail> toggleLike(
            @PathVariable Long id,
            Authentication authentication) {
        return ResponseEntity.ok(
                reviewService.toggleLike(id, authentication)
        );
    }
}