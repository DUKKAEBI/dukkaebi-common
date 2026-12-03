package com.ducami.common.security.jwt;

import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtAudienceValidator;

public class JwtValidator implements OAuth2TokenValidator<Jwt> {

    private final JwtAudienceValidator audienceValidator =
            new JwtAudienceValidator(JwtPayloadParser.AUDIENCE);

    @Override
    public OAuth2TokenValidatorResult validate(Jwt jwt) {
        var audience = audienceValidator.validate(jwt);
        if (audience.hasErrors()) {
            return audience;
        }
        try {
            JwtPayloadParser.parse(jwt);
            return OAuth2TokenValidatorResult.success();
        } catch (IllegalArgumentException error) {
            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error(OAuth2ErrorCodes.INVALID_TOKEN, "Invalid access token", null));
        }
    }
}
