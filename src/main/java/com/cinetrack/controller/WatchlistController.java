package com.cinetrack.controller;

import com.cinetrack.dto.PagedResponse;
import com.cinetrack.dto.WatchlistDto;
import com.cinetrack.service.WatchlistService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/watchlist")
@RequiredArgsConstructor
@Tag(name = "Watchlist", description = "User watchlist management")
public class WatchlistController {

    private final WatchlistService watchlistService;

    @GetMapping("/user/{userId}")
    @Operation(summary = "Get user's watchlist")
    public ResponseEntity<PagedResponse<WatchlistDto.WatchlistEntrySummary>> getUserWatchlist(
            @PathVariable Long userId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {

        return ResponseEntity.ok(
                watchlistService.getUserWatchlist(
                        userId, status, page, size, authentication
                )
        );
    }

    @GetMapping("/my")
    @Operation(summary = "Get my watchlist")
    public ResponseEntity<PagedResponse<WatchlistDto.WatchlistEntrySummary>> getMyWatchlist(
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            Authentication authentication) {

        var principal =
                (com.cinetrack.security.UserPrincipal) authentication.getPrincipal();

        return ResponseEntity.ok(
                watchlistService.getUserWatchlist(
                        principal.getId(),
                        status,
                        page,
                        size,
                        authentication
                )
        );
    }

    @PostMapping
    @Operation(summary = "Add movie to watchlist")
    public ResponseEntity<WatchlistDto.WatchlistEntrySummary> addToWatchlist(
            @Valid @RequestBody WatchlistDto.AddToWatchlistRequest request,
            Authentication authentication) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(watchlistService.addToWatchlist(request, authentication));
    }

    @PutMapping("/{entryId}")
    @Operation(summary = "Update watchlist entry")
    public ResponseEntity<WatchlistDto.WatchlistEntrySummary> updateEntry(
            @PathVariable Long entryId,
            @Valid @RequestBody WatchlistDto.UpdateWatchlistRequest request,
            Authentication authentication) {

        return ResponseEntity.ok(
                watchlistService.updateWatchlistEntry(
                        entryId,
                        request,
                        authentication
                )
        );
    }

    @DeleteMapping("/{entryId}")
    @Operation(summary = "Remove from watchlist")
    public ResponseEntity<Void> removeFromWatchlist(
            @PathVariable Long entryId,
            Authentication authentication) {

        watchlistService.removeFromWatchlist(entryId, authentication);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/favorites")
    @Operation(summary = "Get my favourite movies")
    public ResponseEntity<List<WatchlistDto.WatchlistEntrySummary>> getFavorites(
            Authentication authentication) {

        return ResponseEntity.ok(
                watchlistService.getFavorites(authentication)
        );
    }
}