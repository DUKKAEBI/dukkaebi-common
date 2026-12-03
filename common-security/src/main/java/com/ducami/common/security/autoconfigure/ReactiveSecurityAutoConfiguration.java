package com.ducami.common.security.autoconfigure;

import com.ducami.common.security.jwt.DukkaebiJwtAuthenticationConverter;
import com.ducami.common.security.properties.SecurityProperties;
import com.ducami.common.security.reactive.ReactiveSecurityErrors;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.security.web.server.ServerAuthenticationEntryPoint;
import org.springframework.security.web.server.authorization.ServerAccessDeniedHandler;
import org.springframework.security.web.server.context.NoOpServerSecurityContextRepository;
import tools.jackson.databind.json.JsonMapper;

@AutoConfiguration(
        beforeName = {
            "org.springframework.boot.security.autoconfigure.web.reactive.ReactiveWebSecurityAutoConfiguration",
            "org.springframework.boot.security.autoconfigure.actuate.web.reactive.ReactiveManagementWebSecurityAutoConfiguration",
            "org.springframework.boot.security.oauth2.server.resource.autoconfigure.reactive.ReactiveOAuth2ResourceServerAutoConfiguration"
        })
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.REACTIVE)
@EnableWebFluxSecurity
@EnableConfigurationProperties(SecurityProperties.class)
@Import(JwtSecurityConfiguration.class)
@RequiredArgsConstructor
public class ReactiveSecurityAutoConfiguration {

    private final SecurityProperties properties;

    @Bean
    @ConditionalOnMissingBean
    public ReactiveSecurityErrors reactiveSecurityErrors(JsonMapper mapper) {
        return new ReactiveSecurityErrors(mapper);
    }

    @Bean
    @ConditionalOnMissingBean(SecurityWebFilterChain.class)
    public SecurityWebFilterChain dukkaebiSecurityWebFilterChain(
            ServerHttpSecurity http,
            ReactiveSecurityErrors errors,
            DukkaebiJwtAuthenticationConverter converter) {
        var unauthorized = unauthorizedHandler(errors);
        var forbidden = forbiddenHandler(errors);
        var reactiveConverter = new ReactiveJwtAuthenticationConverterAdapter(converter);

        return http.cors(Customizer.withDefaults())
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .requestCache(ServerHttpSecurity.RequestCacheSpec::disable)
                .securityContextRepository(NoOpServerSecurityContextRepository.getInstance())
                .authorizeExchange(this::configureAuthorization)
                .oauth2ResourceServer(oauth2 ->
                        oauth2.jwt(jwt -> jwt.jwtAuthenticationConverter(reactiveConverter))
                                .authenticationEntryPoint(unauthorized)
                                .accessDeniedHandler(forbidden))
                .exceptionHandling(exceptions ->
                        exceptions
                                .authenticationEntryPoint(unauthorized)
                                .accessDeniedHandler(forbidden))
                .build();
    }

    private void configureAuthorization(ServerHttpSecurity.AuthorizeExchangeSpec requests) {
        for (var endpoint : properties.roleEndpoints()) {
            requests.pathMatchers(endpoint.method(), endpoint.path())
                    .hasAnyRole(endpoint.roles().toArray(String[]::new));
        }
        for (var endpoint : properties.publicEndpoints()) {
            requests.pathMatchers(endpoint.method(), endpoint.path()).permitAll();
        }
        requests.anyExchange().authenticated();
    }

    private ServerAuthenticationEntryPoint unauthorizedHandler(ReactiveSecurityErrors errors) {
        return (exchange, error) -> errors.unauthorized(exchange);
    }

    private ServerAccessDeniedHandler forbiddenHandler(ReactiveSecurityErrors errors) {
        return (exchange, error) -> errors.forbidden(exchange);
    }
}
