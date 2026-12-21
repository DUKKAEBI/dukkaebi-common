package com.ducami.common.security.jwt;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.ducami.common.security.authentication.JwtPrincipal;
import com.ducami.common.security.autoconfigure.JwtSecurityConfiguration;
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
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtValidators;

public class JwtPayloadTest {

    private static final Instant NOW = Instant.parse("2026-12-01T00:00:00Z");
    private static final UUID SESSION_ID = UUID.fromString("6d3a2012-07c7-4b81-a852-4a2764a32721");

    @Test
    public void constructor_copiesRoles() {
        var roles = new HashSet<>(Set.of("MEMBER"));
        var payload = new JwtPrincipal(42, SESSION_ID, roles);

        roles.add("ADMIN");

        assertThat(payload.roles()).containsExactly("MEMBER");
    }

    @Test
    public void authentication_usesAllSignedRoles() {
        var jwt = token().claim("roles", List.of("MEMBER", "ADMIN")).build();
        var converter = new DukkaebiJwtAuthenticationConverter();
        var authentication = converter.convert(jwt);

        assertThat(authentication.getPrincipal())
                .isEqualTo(new JwtPrincipal(42, SESSION_ID, Set.of("ADMIN", "MEMBER")));
        assertThat(authentication.getToken()).isSameAs(jwt);
        assertThat(authentication.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .containsExactlyInAnyOrder(
                        "ROLE_MEMBER", "ROLE_ADMIN", FactorGrantedAuthority.BEARER_AUTHORITY);
        assertThat(JwtPayloadParser.parse(jwt).sessionId()).isEqualTo(SESSION_ID);
    }

    @Test
    public void authenticationBuilder_preservesPrincipalAndJwt() {
        var jwt = token().claim("roles", List.of("MEMBER")).build();
        var authentication = new DukkaebiJwtAuthenticationConverter().convert(jwt);

        var rebuilt =
                authentication.toBuilder()
                        .authorities(authorities ->
                                authorities.add(new SimpleGrantedAuthority("ROLE_ADMIN")))
                        .build();

        assertThat(rebuilt.getPrincipal()).isEqualTo(authentication.getPrincipal());
        assertThat(rebuilt.getToken()).isSameAs(jwt);
        assertThat(rebuilt.getName()).isEqualTo("42");
        assertThat(rebuilt.isAuthenticated()).isTrue();
        assertThat(rebuilt.getAuthorities())
                .extracting(GrantedAuthority::getAuthority)
                .contains("ROLE_MEMBER", "ROLE_ADMIN");
    }

    @Test
    public void read_requiresNonEmptyRolesArray() {
        var builder = token().claim("role", "ADMIN");
        assertThatThrownBy(() -> JwtPayloadParser.parse(builder.build()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> JwtPayloadParser.parse(builder.claim("roles", List.of()).build()))
                .isInstanceOf(IllegalArgumentException.class);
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
                                config.jwtValidator(beans.getBeanProvider(Clock.class))));
        var builder = token().claim("roles", List.of("MEMBER"));
        assertThat(validator.validate(builder.build()).hasErrors()).isFalse();

        var wrongSubject = builder.subject("0").build();
        var wrongAudience = builder.subject("42").audience(List.of("another-api")).build();
        builder.audience(List.of(JwtConstants.AUDIENCE));
        var boundary = builder.expiresAt(NOW).build();
        var expired = builder.expiresAt(NOW.minusSeconds(1)).build();
        var missingExpiration = builder.claims(claims -> claims.remove("exp")).build();

        for (var jwt : List.of(wrongSubject, wrongAudience, boundary, expired, missingExpiration)) {
            assertThat(validator.validate(jwt).hasErrors()).isTrue();
        }
    }

    @Test
    void validationRejectsAmbiguousClaimsAndMissingMetadata() {
        var validator = new JwtValidator(Clock.fixed(NOW, ZoneOffset.UTC));
        for (var jwt :
                List.of(
                        token().claim("roles", List.of("MEMBER")).header("alg", "HS256").build(),
                        token().claim("roles", List.of("MEMBER"))
                                .issuedAt(NOW.plusSeconds(1))
                                .build(),
                        token().claim("roles", List.of("MEMBER")).claim("sid", "0-0-0-0-1").build(),
                        token().claim("roles", List.of("MEMBER")).subject("+42").build(),
                        token().claim("roles", List.of("MEMBER")).subject("042").build(),
                        token().claim("roles", List.of("MEMBER", "MEMBER")).build(),
                        token().claim("roles", List.of("ROLE_ADMIN")).build(),
                        token().claim("roles", List.of("MEMBER"))
                                .claims(c -> c.remove("iat"))
                                .build(),
                        token().claim("roles", List.of("MEMBER"))
                                .claims(c -> c.remove("jti"))
                                .build())) {
            assertThat(validator.validate(jwt).hasErrors()).isTrue();
        }
    }

    private static Jwt.Builder token() {
        return Jwt.withTokenValue("token")
                .header("alg", "RS256")
                .subject("42")
                .audience(List.of("dukkaebi-api"))
                .claim("sid", SESSION_ID.toString())
                .claim("jti", UUID.randomUUID().toString())
                .issuedAt(NOW.minusSeconds(30))
                .expiresAt(NOW.plusSeconds(60));
    }
}
