package com.ducami.common.security.reactive;

import com.ducami.common.core.exception.CommonStatusCode;
import com.ducami.common.core.response.BaseResponse;
import com.ducami.common.core.response.ErrorResponse;
import com.ducami.common.security.authentication.SessionUnavailableException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.server.ServerAuthenticationEntryPoint;
import org.springframework.security.web.server.authorization.ServerAccessDeniedHandler;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

@RequiredArgsConstructor
public class ReactiveSecurityExceptionHandler
        implements ServerAuthenticationEntryPoint, ServerAccessDeniedHandler {

    private final JsonMapper mapper;

    @Override
    public Mono<Void> commence(ServerWebExchange exchange, AuthenticationException failure) {
        if (failure instanceof SessionUnavailableException) {
            return write(exchange, CommonStatusCode.SERVICE_UNAVAILABLE);
        }
        exchange.getResponse().getHeaders().set(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        return write(exchange, CommonStatusCode.UNAUTHORIZED);
    }

    @Override
    public Mono<Void> handle(ServerWebExchange exchange, AccessDeniedException failure) {
        return write(exchange, CommonStatusCode.FORBIDDEN);
    }

    private Mono<Void> write(ServerWebExchange exchange, CommonStatusCode code) {
        var response = exchange.getResponse();
        response.setStatusCode(HttpStatusCode.valueOf(code.getStatus()));
        response.getHeaders().setContentType(MediaType.APPLICATION_JSON);
        var body = new BaseResponse<>(new ErrorResponse(code));
        return response.writeWith(
                Mono.fromSupplier(
                        () -> response.bufferFactory().wrap(mapper.writeValueAsBytes(body))));
    }
}
