package com.ducami.common.security.autoconfigure;

import com.ducami.common.security.jwt.DukkaebiJwtAuthenticationConverter;
import com.ducami.common.security.properties.SecurityProperties;
import com.ducami.common.security.servlet.ServletSecurityErrors;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.AuthorizeHttpRequestsConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import tools.jackson.databind.json.JsonMapper;

@AutoConfiguration(
        beforeName = {
            "org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration",
            "org.springframework.boot.security.autoconfigure.actuate.web.servlet.ManagementWebSecurityAutoConfiguration",
            "org.springframework.boot.security.oauth2.server.resource.autoconfigure.servlet.OAuth2ResourceServerAutoConfiguration"
        })
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@EnableWebSecurity
@EnableConfigurationProperties(SecurityProperties.class)
@Import(JwtSecurityConfiguration.class)
@RequiredArgsConstructor
public class ServletSecurityAutoConfiguration {

    private final SecurityProperties properties;

    @Bean
    @ConditionalOnMissingBean
    public ServletSecurityErrors servletSecurityErrors(JsonMapper mapper) {
        return new ServletSecurityErrors(mapper);
    }

    @Bean
    @ConditionalOnMissingBean(SecurityFilterChain.class)
    public SecurityFilterChain dukkaebiSecurityFilterChain(
            HttpSecurity http,
            ServletSecurityErrors errors,
            DukkaebiJwtAuthenticationConverter converter)
            throws Exception {
        var unauthorized = unauthorizedHandler(errors);
        var forbidden = forbiddenHandler(errors);

        return http.csrf(AbstractHttpConfigurer::disable)
                .requestCache(AbstractHttpConfigurer::disable)
                .sessionManagement(
                        session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(this::configureAuthorization)
                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(converter))
                                .authenticationEntryPoint(unauthorized)
                                .accessDeniedHandler(forbidden))
                .exceptionHandling(exceptions ->
                        exceptions
                                .authenticationEntryPoint(unauthorized)
                                .accessDeniedHandler(forbidden))
                .build();
    }

    private void configureAuthorization(
            AuthorizeHttpRequestsConfigurer<HttpSecurity>.AuthorizationManagerRequestMatcherRegistry
                    requests) {
        for (var endpoint : properties.roleEndpoints()) {
            requests.requestMatchers(endpoint.method(), endpoint.path())
                    .hasAnyRole(endpoint.roles().toArray(String[]::new));
        }
        for (var endpoint : properties.publicEndpoints()) {
            requests.requestMatchers(endpoint.method(), endpoint.path()).permitAll();
        }
        requests.anyRequest().authenticated();
    }

    private AuthenticationEntryPoint unauthorizedHandler(ServletSecurityErrors errors) {
        return (request, response, error) -> errors.unauthorized(response);
    }

    private AccessDeniedHandler forbiddenHandler(ServletSecurityErrors errors) {
        return (request, response, error) -> errors.forbidden(response);
    }
}
