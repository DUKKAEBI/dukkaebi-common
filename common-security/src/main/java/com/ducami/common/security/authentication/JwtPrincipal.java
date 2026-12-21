package com.ducami.common.security.authentication;

import java.util.Objects;
import java.util.Set;
import java.util.UUID;

public record JwtPrincipal(long userId, UUID sessionId, Set<String> roles) {

    public JwtPrincipal {
        if (userId <= 0) {
            throw new IllegalArgumentException("User ID must be positive");
        }
        Objects.requireNonNull(sessionId, "sessionId");
        roles = Set.copyOf(roles);
        if (roles.isEmpty()) {
            throw new IllegalArgumentException("Missing roles");
        }
    }
}
