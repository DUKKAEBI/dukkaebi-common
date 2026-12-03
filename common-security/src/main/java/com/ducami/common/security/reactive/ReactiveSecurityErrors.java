package com.ducami.common.security.reactive;

import com.ducami.common.core.exception.CommonStatusCode;
import com.ducami.common.core.response.BaseResponse;
import com.ducami.common.core.response.ErrorResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;
import tools.jackson.databind.json.JsonMapper;

@RequiredArgsConstructor
public class ReactiveSecurityErrors {

    private final JsonMapper mapper;

    public Mono<Void> unauthorized(ServerWebExchange exchange) {
        exchange.getResponse().getHeaders().set(HttpHeaders.WWW_AUTHENTICATE, "Bearer");
        return write(exchange, CommonStatusCode.UNAUTHORIZED);
    }

    public Mono<Void> forbidden(ServerWebExchange exchange) {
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
