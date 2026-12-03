package com.ducami.common.core.exception;

/** Implemented by each service's business error codes. */
public interface StatusCode {

    String getCode();

    int getStatus();

    String getMessage();

    default DomainException failure() {
        return DomainException.of(this);
    }
}
