package com.ducami.common.security.jwt;

import com.ducami.common.security.authentication.JwtPrincipal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Pattern;
import org.springframework.security.oauth2.jwt.Jwt;

public final class JwtPayloadParser {

    private static final Pattern ROLE_NAME = Pattern.compile("[A-Z][A-Z0-9_]*");

    private JwtPayloadParser() {}

    public static JwtPrincipal parse(Jwt jwt) {
        return new JwtPrincipal(
                parseUserId(jwt.getSubject()),
                parseSessionId(jwt.getClaims().get(JwtConstants.SESSION_ID)),
                parseRoles(jwt.getClaims().get(JwtConstants.ROLES)));
    }

    private static long parseUserId(String subject) {
        long userId = Long.parseLong(subject);
        if (userId <= 0 || !Long.toString(userId).equals(subject)) {
            throw new IllegalArgumentException("User ID must be positive");
        }
        return userId;
    }

    private static UUID parseSessionId(Object claim) {
        if (!(claim instanceof String id)) {
            throw new IllegalArgumentException("Session ID must be a UUID string");
        }
        UUID sessionId = UUID.fromString(id);
        if (!sessionId.toString().equals(id)) {
            throw new IllegalArgumentException("Invalid session ID");
        }
        return sessionId;
    }

    private static Set<String> parseRoles(Object claim) {
        if (!(claim instanceof List<?> names) || names.isEmpty()) {
            throw new IllegalArgumentException("Roles must be a non-empty array");
        }
        Set<String> roles = new HashSet<>();
        for (Object name : names) {
            if (!(name instanceof String role)
                    || role.startsWith(JwtConstants.ROLE_PREFIX)
                    || !ROLE_NAME.matcher(role).matches()) {
                throw new IllegalArgumentException("Invalid role name");
            }
            if (!roles.add(role)) {
                throw new IllegalArgumentException("Duplicate role");
            }
        }
        return roles;
    }
}
