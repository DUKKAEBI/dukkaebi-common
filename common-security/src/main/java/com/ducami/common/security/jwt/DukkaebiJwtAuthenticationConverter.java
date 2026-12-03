package com.ducami.common.security.jwt;

import com.ducami.common.security.authentication.DukkaebiJwtAuthenticationToken;
import com.ducami.common.security.authentication.JwtPrincipal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.FactorGrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;

public class DukkaebiJwtAuthenticationConverter
        implements Converter<Jwt, AbstractAuthenticationToken> {

    @Override
    public DukkaebiJwtAuthenticationToken convert(Jwt jwt) {
        JwtPayload payload;
        try {
            payload = JwtPayloadParser.parse(jwt);
        } catch (IllegalArgumentException error) {
            throw new InvalidBearerTokenException("Invalid access token", error);
        }

        List<GrantedAuthority> authorities = new ArrayList<>();
        for (String role : payload.roles()) {
            authorities.add(new SimpleGrantedAuthority(JwtPayloadParser.ROLE_PREFIX + role));
        }
        authorities.add(
                FactorGrantedAuthority.fromAuthority(FactorGrantedAuthority.BEARER_AUTHORITY));
        var principal = new JwtPrincipal(payload.userId(), payload.sessionId());
        return new DukkaebiJwtAuthenticationToken(jwt, principal, authorities);
    }
}
