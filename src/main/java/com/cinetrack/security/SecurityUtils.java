package com.cinetrack.security;

import com.cinetrack.exception.UnauthorizedException;
import org.springframework.security.core.Authentication;

public class SecurityUtils {

    public static UserPrincipal getCurrentUser(Authentication auth) {
        if (auth == null || !auth.isAuthenticated()) {
            throw new UnauthorizedException("Authentication required");
        }

        Object principal = auth.getPrincipal();

        if (principal instanceof UserPrincipal up) {
            return up;
        }

        throw new UnauthorizedException("Invalid authentication principal");
    }

    public static Long getCurrentUserId(Authentication auth) {
        return getCurrentUser(auth).getId();
    }
}