package com.ducami.common.security.servlet;

import com.ducami.common.security.authentication.DukkaebiJwtAuthenticationToken;
import com.ducami.common.security.authentication.SessionUnavailableException;
import com.ducami.common.security.jwt.DukkaebiJwtAuthenticationConverter;
import com.ducami.common.security.jwt.JwtSession;
import lombok.RequiredArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.dao.DataAccessException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;

@RequiredArgsConstructor
public final class RedisJwtAuthenticationConverter
        implements Converter<Jwt, DukkaebiJwtAuthenticationToken> {

    private final DukkaebiJwtAuthenticationConverter converter;
    private final StringRedisTemplate redis;

    @Override
    public DukkaebiJwtAuthenticationToken convert(Jwt jwt) {
        var authentication = converter.convert(jwt);
        var principal = authentication.getPrincipal();
        try {
            var roles =
                    redis.opsForHash()
                            .get(
                                    JwtSession.key(principal.userId()),
                                    principal.sessionId().toString());
            if (!JwtSession.roles(principal.roles()).equals(roles)) {
                throw new InvalidBearerTokenException("Inactive login");
            }
            return authentication;
        } catch (DataAccessException unavailable) {
            throw new SessionUnavailableException(unavailable);
        }
    }
}
