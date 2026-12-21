package com.ducami.common.security.authentication;

import org.springframework.security.core.AuthenticationException;

public final class SessionUnavailableException extends AuthenticationException {

    public SessionUnavailableException(Throwable cause) {
        super("Login state unavailable", cause);
    }
}
