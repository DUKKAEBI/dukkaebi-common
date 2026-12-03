package com.ducami.common.security.jwt;

import java.util.Set;
import java.util.UUID;

public record JwtPayload(
        long userId,
        UUID sessionId,
        Set<String> roles
) {

    public JwtPayload {
        roles = Set.copyOf(roles);
    }
}
