package com.ducami.common.security.jwt.model;

import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.util.StringUtils;

public record JwtPayload(
        long userId,
        UUID sessionId,
        Set<String> roles
) {

    public static final String AUDIENCE = "dukkaebi-api";
    public static final String SESSION_ID_CLAIM = "sid";
    public static final String ROLES_CLAIM = "roles";
    public static final String LEGACY_ROLE_CLAIM = "role";
    public static final String ROLE_PREFIX = "ROLE_";
    private static final Pattern ROLE_PATTERN = Pattern.compile("[A-Z][A-Z0-9_]*");

    public JwtPayload {
        if (userId <= 0) {
            throw new IllegalArgumentException("userId must be positive");
        }
        Objects.requireNonNull(sessionId, "sessionId must not be null");
        if (roles == null || roles.isEmpty()) {
            throw new IllegalArgumentException("roles must not be empty");
        }
        roles = Set.copyOf(roles);
    }

    public static JwtPayload read(Jwt jwt) {
        long userId = parseUserId(jwt.getSubject());
        UUID sessionId = parseSessionId(jwt.getClaimAsString(SESSION_ID_CLAIM));
        Set<String> roles = readRoles(jwt);

        return new JwtPayload(userId, sessionId, roles);
    }

    private static long parseUserId(String subject) {
        if (!StringUtils.hasText(subject)) {
            throw invalidToken();
        }
        try {
            long userId = Long.parseLong(subject);
            if (userId <= 0) {
                throw invalidToken();
            }
            return userId;
        } catch (NumberFormatException error) {
            throw invalidToken();
        }
    }

    private static UUID parseSessionId(String rawSessionId) {
        if (!StringUtils.hasText(rawSessionId)) {
            throw invalidToken();
        }
        try {
            return UUID.fromString(rawSessionId);
        } catch (IllegalArgumentException error) {
            throw invalidToken();
        }
    }

    private static Set<String> readRoles(Jwt jwt) {
        return extractRawRoles(jwt).stream()
                .map(JwtPayload::parseRole)
                .collect(Collectors.toUnmodifiableSet());
    }

    private static List<?> extractRawRoles(Jwt jwt) {
        Object values = jwt.getClaims().get(ROLES_CLAIM);
        if (!jwt.hasClaim(ROLES_CLAIM)
            && jwt.getClaims().get(LEGACY_ROLE_CLAIM) instanceof String legacyRole)
        {
            values = List.of(legacyRole);
        }
        if (!(values instanceof List<?> names) || names.isEmpty()) {
            throw invalidToken();
        }
        return names;
    }

    private static String parseRole(Object value) {
        if (!(value instanceof String role)
            || role.startsWith(ROLE_PREFIX)
            || !ROLE_PATTERN.matcher(role).matches()) {
            throw invalidToken();
        }
        return role;
    }

    private static InvalidBearerTokenException invalidToken() {
        return new InvalidBearerTokenException("Invalid access token");
    }
}
