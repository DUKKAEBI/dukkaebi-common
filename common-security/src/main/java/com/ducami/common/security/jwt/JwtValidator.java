package com.ducami.common.security.jwt;

import java.time.Clock;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtAudienceValidator;

public class JwtValidator implements OAuth2TokenValidator<Jwt> {

    private final Clock clock;
    private final JwtAudienceValidator audienceValidator =
            new JwtAudienceValidator(JwtConstants.AUDIENCE);

    public JwtValidator(Clock clock) {
        this.clock = clock;
    }

    @Override
    public OAuth2TokenValidatorResult validate(Jwt jwt) {
        var now = clock.instant();
        if (!"RS256".equals(jwt.getHeaders().get("alg"))
                || jwt.getIssuedAt() == null
                || jwt.getIssuedAt().isAfter(now)
                || jwt.getExpiresAt() == null
                || !jwt.getExpiresAt().isAfter(now)
                || !(jwt.getClaims().get("jti") instanceof String id)
                || id.isBlank()) {
            return invalidToken();
        }
        var audience = audienceValidator.validate(jwt);
        if (audience.hasErrors()) {
            return audience;
        }
        try {
            JwtPayloadParser.parse(jwt);
            return OAuth2TokenValidatorResult.success();
        } catch (IllegalArgumentException error) {
            return invalidToken();
        }
    }

    private OAuth2TokenValidatorResult invalidToken() {
        return OAuth2TokenValidatorResult.failure(
                new OAuth2Error(OAuth2ErrorCodes.INVALID_TOKEN, "Invalid access token", null));
    }
}
