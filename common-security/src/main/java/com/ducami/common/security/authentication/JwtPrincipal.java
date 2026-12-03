package com.ducami.common.security.authentication;

import java.util.UUID;

public record JwtPrincipal(
        long userId,
        UUID sessionId
) {}
