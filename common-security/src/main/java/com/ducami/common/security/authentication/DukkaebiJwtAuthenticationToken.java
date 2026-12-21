package com.ducami.common.security.authentication;

import java.util.Collection;
import java.util.Map;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.AbstractOAuth2TokenAuthenticationToken;
import org.springframework.util.Assert;

public final class DukkaebiJwtAuthenticationToken
        extends AbstractOAuth2TokenAuthenticationToken<Jwt> {

    public DukkaebiJwtAuthenticationToken(
            Jwt jwt, JwtPrincipal principal, Collection<? extends GrantedAuthority> authorities) {
        super(jwt, principal, jwt, authorities);
        setAuthenticated(true);
    }

    private DukkaebiJwtAuthenticationToken(Builder builder) {
        super(builder);
    }

    @Override
    public JwtPrincipal getPrincipal() {
        return (JwtPrincipal) super.getPrincipal();
    }

    @Override
    public String getName() {
        return Long.toString(getPrincipal().userId());
    }

    @Override
    public Map<String, Object> getTokenAttributes() {
        return getToken().getClaims();
    }

    @Override
    public Builder toBuilder() {
        return new Builder(this);
    }

    public static final class Builder
            extends AbstractOAuth2TokenAuthenticationBuilder<Jwt, Builder> {

        private Builder(DukkaebiJwtAuthenticationToken token) {
            super(token);
        }

        @Override
        public Builder principal(Object principal) {
            Assert.isInstanceOf(JwtPrincipal.class, principal);
            return super.principal(principal);
        }

        @Override
        public DukkaebiJwtAuthenticationToken build() {
            return new DukkaebiJwtAuthenticationToken(this);
        }
    }
}
