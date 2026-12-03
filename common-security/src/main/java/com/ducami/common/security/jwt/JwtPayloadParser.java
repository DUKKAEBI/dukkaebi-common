package com.ducami.common.security.jwt;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.security.oauth2.jwt.Jwt;

public final class JwtPayloadParser {

    public static final String AUDIENCE = "dukkaebi-api";
    public static final String SESSION_ID_CLAIM = "sid";
    public static final String ROLES_CLAIM = "roles";
    static final String ROLE_PREFIX = "ROLE_";
    private static final Pattern ROLE_NAME = Pattern.compile("[A-Z][A-Z0-9_]*");

    private JwtPayloadParser() {}

    public static JwtPayload parse(Jwt jwt) {
        long userId = Long.parseLong(jwt.getSubject());
        if (userId <= 0) {
            throw new IllegalArgumentException("User ID must be positive");
        }
        Object sessionId = jwt.getClaims().get(SESSION_ID_CLAIM);
        if (!(sessionId instanceof String id)) {
            throw new IllegalArgumentException("Session ID must be a UUID string");
        }
        return new JwtPayload(
                userId, UUID.fromString(id), parseRoles(jwt.getClaims().get(ROLES_CLAIM)));
    }

    private static Set<String> parseRoles(Object claim) {
        if (!(claim instanceof List<?> names) || names.isEmpty()) {
            throw new IllegalArgumentException("Roles must be a non-empty array");
        }
        Set<String> roles = new HashSet<>();
        for (Object name : names) {
            if (!(name instanceof String role)
                    || role.startsWith(ROLE_PREFIX)
                    || !ROLE_NAME.matcher(role).matches()) {
                throw new IllegalArgumentException("Invalid role name");
            }
            roles.add(role);
        }
        return roles;
    }
}
