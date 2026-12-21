package com.ducami.common.security.autoconfigure;

import com.ducami.common.security.jwt.DukkaebiJwtAuthenticationConverter;
import com.ducami.common.security.jwt.JwtValidator;
import java.time.Clock;
import java.time.Duration;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jwt.JwtTimestampValidator;

@Configuration(proxyBeanMethods = false)
public class JwtSecurityConfiguration {

    @Bean
    public JwtTimestampValidator accessTokenTimestampValidator(ObjectProvider<Clock> clocks) {
        var validator = new JwtTimestampValidator(Duration.ZERO);
        validator.setAllowEmptyExpiryClaim(false);
        validator.setClock(clocks.getIfAvailable(Clock::systemUTC));
        return validator;
    }

    @Bean
    public JwtValidator jwtValidator(ObjectProvider<Clock> clocks) {
        return new JwtValidator(clocks.getIfAvailable(Clock::systemUTC));
    }

    @Bean
    @ConditionalOnMissingBean(DukkaebiJwtAuthenticationConverter.class)
    public DukkaebiJwtAuthenticationConverter dukkaebiJwtAuthenticationConverter() {
        return new DukkaebiJwtAuthenticationConverter();
    }
}
