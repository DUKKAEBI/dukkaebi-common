package com.ducami.common.security.servlet;

import jakarta.servlet.http.HttpServletRequest;
import java.util.Collections;
import org.springframework.http.HttpHeaders;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.web.authentication.BearerTokenAuthenticationConverter;
import org.springframework.security.web.authentication.AuthenticationConverter;

public final class JwtExtractor implements AuthenticationConverter {

    private final BearerTokenAuthenticationConverter bearer =
            new BearerTokenAuthenticationConverter();

    @Override
    public Authentication convert(HttpServletRequest request) {
        if (Collections.list(request.getHeaders(HttpHeaders.AUTHORIZATION)).size() > 1) {
            throw new InvalidBearerTokenException("Multiple Authorization headers");
        }
        return bearer.convert(request);
    }
}
