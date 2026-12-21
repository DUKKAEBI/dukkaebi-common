package com.ducami.common.security.jwt;

import java.util.Collection;

/** Gateway and API services only have read access to the active roles for each login. */
public final class JwtSession {

    private JwtSession() {}

    public static String key(long userId) {
        return "auth:sessions:{" + userId + "}";
    }

    public static String roles(Collection<String> names) {
        return String.join(",", names.stream().sorted().toList());
    }
}
