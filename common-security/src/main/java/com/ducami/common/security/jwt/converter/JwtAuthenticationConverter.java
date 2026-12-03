package com.ducami.common.security.jwt.converter;

import com.ducami.common.security.authentication.JwtPrincipal;
import com.ducami.common.security.jwt.model.JwtPayload;
import java.util.ArrayList;
import java.util.Collection;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.FactorGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.oauth2.server.resource.authentication.JwtGrantedAuthoritiesConverter;

public class JwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final JwtGrantedAuthoritiesConverter roles =
            authoritiesConverter(JwtPayload.ROLES_CLAIM);
    private final JwtGrantedAuthoritiesConverter legacyRole =
            authoritiesConverter(JwtPayload.LEGACY_ROLE_CLAIM);

    @Override
    public JwtAuthenticationToken convert(Jwt jwt) {
        var payload = JwtPayload.read(jwt);
        var principal = new JwtPrincipal(payload.userId(), payload.sessionId());
        var roleConverter = jwt.hasClaim(JwtPayload.ROLES_CLAIM) ? roles : legacyRole;
        var authorities = new ArrayList<>(roleConverter.convert(jwt));
        authorities.add(
                FactorGrantedAuthority.fromAuthority(FactorGrantedAuthority.BEARER_AUTHORITY));
        return new PrincipalAuthenticationToken(jwt, authorities, principal);
    }

    private static JwtGrantedAuthoritiesConverter authoritiesConverter(String claimName) {
        var converter = new JwtGrantedAuthoritiesConverter();
        converter.setAuthoritiesClaimName(claimName);
        converter.setAuthorityPrefix(JwtPayload.ROLE_PREFIX);
        return converter;
    }

    private static final class PrincipalAuthenticationToken extends JwtAuthenticationToken {

        private final JwtPrincipal principal;

        private PrincipalAuthenticationToken(
                Jwt jwt,
                Collection<? extends GrantedAuthority> authorities,
                JwtPrincipal principal) {
            super(jwt, authorities);
            this.principal = principal;
        }

        @Override
        public JwtPrincipal getPrincipal() {
            return principal;
        }
    }
}
