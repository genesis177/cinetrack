package com.cinetrack.controller;

import com.cinetrack.dto.PagedResponse;
import com.cinetrack.dto.UserDto;
import com.cinetrack.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User profile endpoints")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    @Operation(summary = "Get my profile")
    public ResponseEntity<UserDto.UserProfile> getMyProfile(Authentication authentication) {
        return ResponseEntity.ok(userService.getMyProfile(authentication));
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get user profile by ID")
    public ResponseEntity<UserDto.UserProfile> getUserProfile(
            @PathVariable Long userId,
            Authentication authentication) {
        return ResponseEntity.ok(userService.getProfile(userId, authentication));
    }

    @PutMapping("/me")
    @Operation(summary = "Update my profile")
    public ResponseEntity<UserDto.UserProfile> updateProfile(
            @Valid @RequestBody UserDto.UpdateProfileRequest request,
            Authentication authentication) {
        return ResponseEntity.ok(userService.updateProfile(request, authentication));
    }

    @PostMapping("/me/change-password")
    @Operation(summary = "Change my password")
    public ResponseEntity<Void> changePassword(
            @Valid @RequestBody UserDto.ChangePasswordRequest request,
            Authentication authentication) {

        userService.changePassword(request, authentication);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/search")
    @Operation(summary = "Search users")
    public ResponseEntity<PagedResponse<UserDto.UserSummary>> searchUsers(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {

        return ResponseEntity.ok(userService.searchUsers(query, page, size));
    }
}