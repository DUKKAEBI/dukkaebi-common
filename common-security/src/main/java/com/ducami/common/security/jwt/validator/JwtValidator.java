package com.ducami.common.security.jwt.validator;

import com.ducami.common.security.jwt.model.JwtPayload;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.OAuth2ErrorCodes;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidatorResult;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtAudienceValidator;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;

public class JwtValidator implements OAuth2TokenValidator<Jwt> {

    private final JwtAudienceValidator audienceValidator = new JwtAudienceValidator(JwtPayload.AUDIENCE);

    @Override
    public OAuth2TokenValidatorResult validate(Jwt jwt) {
        var audience = audienceValidator.validate(jwt);
        if (audience.hasErrors()) {
            return audience;
        }
        try {
            JwtPayload.read(jwt);
            return OAuth2TokenValidatorResult.success();
        } catch (InvalidBearerTokenException error) {
            return OAuth2TokenValidatorResult.failure(
                    new OAuth2Error(OAuth2ErrorCodes.INVALID_TOKEN, error.getMessage(), null));
        }
    }
}
