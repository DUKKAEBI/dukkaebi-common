package com.ducami.common.security.jwt.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ducami.common.security.authentication.JwtPrincipal;
import com.ducami.common.security.autoconfigure.JwtSecurityConfiguration;
import com.ducami.common.security.jwt.converter.JwtAuthenticationConverter;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.FactorGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;

public class JwtPayloadTest {

    private static final Instant NOW = Instant.parse("2026-12-01T00:00:00Z");
    private static final UUID SESSION_ID = UUID.fromString("6d3a2012-07c7-4b81-a852-4a2764a32721");

    @Test
    public void constructor_copiesRoles() {
        var roles = new HashSet<>(Set.of("MEMBER"));
        var payload = new JwtPayload(42, SESSION_ID, roles);

        roles.add("ADMIN");

        assertThat(payload.roles()).containsExactly("MEMBER");
    }

    @Test
    public void authentication_usesAllSignedRoles() {
        var jwt = token().claim("roles", List.of("MEMBER", "ADMIN")).build();
        var converter = new JwtAuthenticationConverter();
        var authentication = converter.convert(jwt);

        assertThat(authentication.getPrincipal()).isEqualTo(new JwtPrincipal(42, SESSION_ID));
        assertThat(authentication.getToken()).isSameAs(jwt);
        assertThat(authentication.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .containsExactlyInAnyOrder(
                        "ROLE_MEMBER", "ROLE_ADMIN", FactorGrantedAuthority.BEARER_AUTHORITY);
        assertThat(JwtPayload.read(jwt).sessionId()).isEqualTo(SESSION_ID);
    }

    @Test
    public void read_preservesLegacySingleRoleWithoutOverridingRoles() {
        var builder = token().claim("role", "ADMIN");
        assertThat(JwtPayload.read(builder.build()).roles()).containsExactly("ADMIN");

        var jwt = builder.claim("roles", List.of()).build();
        assertThatThrownBy(() -> JwtPayload.read(jwt))
                .isInstanceOf(InvalidBearerTokenException.class);
    }

    @Test
    public void validation_requiresAnExpirationAndValidAccessClaims() {
        var beans = new StaticListableBeanFactory();
        beans.addBean("clock", Clock.fixed(NOW, ZoneOffset.UTC));
        var config = new JwtSecurityConfiguration();
        var validator =
                JwtValidators.createDefaultWithValidators(
                        List.of(
                                config.accessTokenTimestampValidator(
                                        beans.getBeanProvider(Clock.class)),
                                config.jwtValidator()));
        var builder = token().claim("roles", List.of("MEMBER"));
        assertThat(validator.validate(builder.build()).hasErrors()).isFalse();

        var wrongSubject = builder.subject("0").build();
        var wrongAudience = builder.subject("42").audience(List.of("another-api")).build();
        builder.audience(List.of(JwtPayload.AUDIENCE));
        var expired = builder.expiresAt(NOW.minusSeconds(1)).build();
        var missingExpiration = builder.claims(claims -> claims.remove("exp")).build();

        for (var jwt : List.of(wrongSubject, wrongAudience, expired, missingExpiration)) {
            assertThat(validator.validate(jwt).hasErrors()).isTrue();
        }
    }

    private static Jwt.Builder token() {
        return Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .subject("42")
                .audience(List.of("dukkaebi-api"))
                .claim("sid", SESSION_ID.toString())
                .expiresAt(NOW.plusSeconds(60));
    }
}
