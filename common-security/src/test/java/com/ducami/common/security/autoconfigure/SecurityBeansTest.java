package com.ducami.common.security.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;

import com.ducami.common.security.jwt.DukkaebiJwtAuthenticationConverter;
import com.ducami.common.security.jwt.JwtValidator;
import com.ducami.common.security.reactive.ReactiveJwtExtractor;
import com.ducami.common.security.reactive.ReactiveSecurityExceptionHandler;
import com.ducami.common.security.servlet.JwtExtractor;
import com.ducami.common.security.servlet.ServletSecurityExceptionHandler;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ReactiveWebApplicationContextRunner;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.server.SecurityWebFilterChain;
import tools.jackson.databind.json.JsonMapper;

class SecurityBeansTest {

    private static final AutoConfigurations SECURITY =
            AutoConfigurations.of(
                    ServletSecurityAutoConfiguration.class,
                    ReactiveSecurityAutoConfiguration.class);

    @Test
    void servletServiceOwnsItsFilterChain() {
        new WebApplicationContextRunner()
                .withConfiguration(SECURITY)
                .withBean(JsonMapper.class, () -> JsonMapper.builder().build())
                .run(context ->
                        assertThat(context)
                                .hasSingleBean(ServletSecurityExceptionHandler.class)
                                .hasSingleBean(JwtExtractor.class)
                                .hasSingleBean(JwtValidator.class)
                                .hasSingleBean(DukkaebiJwtAuthenticationConverter.class)
                                .doesNotHaveBean(ReactiveSecurityExceptionHandler.class)
                                .doesNotHaveBean(SecurityFilterChain.class));
    }

    @Test
    void reactiveServiceOwnsItsFilterChain() {
        new ReactiveWebApplicationContextRunner()
                .withConfiguration(SECURITY)
                .withBean(JsonMapper.class, () -> JsonMapper.builder().build())
                .run(context ->
                        assertThat(context)
                                .hasSingleBean(ReactiveSecurityExceptionHandler.class)
                                .hasSingleBean(ReactiveJwtExtractor.class)
                                .hasSingleBean(JwtValidator.class)
                                .hasSingleBean(DukkaebiJwtAuthenticationConverter.class)
                                .doesNotHaveBean(ServletSecurityExceptionHandler.class)
                                .doesNotHaveBean(SecurityWebFilterChain.class));
    }
}
