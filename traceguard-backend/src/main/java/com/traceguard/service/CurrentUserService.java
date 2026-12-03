
package com.traceguard.service;

import com.traceguard.entity.AppUser;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {

    public AppUser getCurrentUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null ||
                !authentication.isAuthenticated() ||
                !(authentication.getPrincipal() instanceof AppUser)) {

            throw new IllegalStateException("User is not authenticated");
        }

        return (AppUser) authentication.getPrincipal();
    }
}
