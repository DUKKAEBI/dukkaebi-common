package com.ducami.common.security.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;

import com.ducami.common.security.authentication.JwtPrincipal;
import com.ducami.common.security.jwt.DukkaebiJwtAuthenticationConverter;
import com.ducami.common.security.reactive.ReactiveJwtExtractor;
import com.ducami.common.security.reactive.ReactiveSecurityExceptionHandler;
import com.ducami.common.security.servlet.JwtExtractor;
import com.ducami.common.security.servlet.ServletSecurityExceptionHandler;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.time.Duration;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.boot.WebApplicationType;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.server.context.WebServerApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.server.resource.authentication.ReactiveJwtAuthenticationConverterAdapter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import tools.jackson.databind.json.JsonMapper;

public class SecurityAutoConfigurationTest {

    private static final String ADMIN_PATH = "/articles/admin/stats";
    private static final String AUDIENCE = "dukkaebi-api";
    private static final UUID SESSION_ID = UUID.randomUUID();

    @ParameterizedTest
    @EnumSource(
            value = WebApplicationType.class,
            names = {"SERVLET", "REACTIVE"})
    public void serviceChainsUseCommonJwtAndErrorBeans(
            WebApplicationType webApplicationType, @TempDir Path directory) throws Exception {
        KeyPair keyPair = KeyPairGenerator.getInstance("RSA").generateKeyPair();
        Path publicKey = writePublicKey(directory, keyPair);
        var encoder =
                NimbusJwtEncoder.withKeyPair(
                                (RSAPublicKey) keyPair.getPublic(),
                                (RSAPrivateKey) keyPair.getPrivate())
                        .build();

        try (var context =
                        new SpringApplicationBuilder(TestApplication.class)
                                .web(webApplicationType)
                                .properties(
                                        "server.address=127.0.0.1",
                                        "server.port=0",
                                        "spring.security.oauth2.resourceserver.jwt.public-key-location="
                                                + publicKey.toUri())
                                .run();
                var client = HttpClient.newHttpClient()) {
            int port = ((WebServerApplicationContext) context).getWebServer().getPort();
            var mapper = context.getBean(JsonMapper.class);

            var publicArticle = get(client, port, "/articles/news", null);
            assertThat(publicArticle.statusCode()).isEqualTo(200);
            assertThat(publicArticle.body()).isEqualTo("news");

            var anonymous = get(client, port, ADMIN_PATH, null);
            assertError(mapper, anonymous, 401, "UNAUTHORIZED");
            assertThat(anonymous.headers().firstValue("WWW-Authenticate")).contains("Bearer");
            assertError(mapper, get(client, port, ADMIN_PATH, "not-a-jwt"), 401, "UNAUTHORIZED");

            Instant expiresAt = Instant.now().plusSeconds(300);
            String member = token(encoder, AUDIENCE, expiresAt, "MEMBER");
            assertError(mapper, get(client, port, ADMIN_PATH, member), 403, "FORBIDDEN");

            String admin = token(encoder, AUDIENCE, expiresAt, "MEMBER", "ADMIN");
            var authenticated = get(client, port, ADMIN_PATH, admin);
            assertThat(authenticated.statusCode()).isEqualTo(200);
            assertThat(mapper.readValue(authenticated.body(), JwtPrincipal.class))
                    .isEqualTo(new JwtPrincipal(42, SESSION_ID, Set.of("ADMIN", "MEMBER")));

            var duplicate =
                    HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + ADMIN_PATH))
                            .header("Authorization", "Bearer " + admin)
                            .header("Authorization", "Bearer " + member)
                            .build();
            assertError(
                    mapper,
                    client.send(duplicate, HttpResponse.BodyHandlers.ofString()),
                    401,
                    "UNAUTHORIZED");
            assertError(
                    mapper,
                    get(client, port, ADMIN_PATH + "?access_token=" + admin, null),
                    401,
                    "UNAUTHORIZED");
            assertError(mapper, get(client, port, ADMIN_PATH, null), 401, "UNAUTHORIZED");

            String wrongAudience = token(encoder, "another-api", expiresAt, "ADMIN");
            assertError(mapper, get(client, port, ADMIN_PATH, wrongAudience), 401, "UNAUTHORIZED");
            String expired = token(encoder, AUDIENCE, Instant.now().minusSeconds(5), "ADMIN");
            assertError(mapper, get(client, port, ADMIN_PATH, expired), 401, "UNAUTHORIZED");
        }
    }

    private static Path writePublicKey(Path directory, KeyPair keyPair) throws Exception {
        String encoded =
                Base64.getMimeEncoder(64, new byte[] {'\n'})
                        .encodeToString(keyPair.getPublic().getEncoded());
        return Files.writeString(
                directory.resolve("public.pem"),
                """
                -----BEGIN PUBLIC KEY-----
                %s
                -----END PUBLIC KEY-----
                """
                        .formatted(encoded));
    }

    private static String token(
            JwtEncoder encoder, String audience, Instant expiresAt, String... roles) {
        var claims =
                JwtClaimsSet.builder()
                        .subject("42")
                        .id(UUID.randomUUID().toString())
                        .issuedAt(Instant.now().minusSeconds(60))
                        .audience(List.of(audience))
                        .claim("sid", SESSION_ID.toString())
                        .claim("roles", List.of(roles))
                        .expiresAt(expiresAt)
                        .build();
        return encoder.encode(JwtEncoderParameters.from(claims)).getTokenValue();
    }

    private static HttpResponse<String> get(HttpClient client, int port, String path, String token)
            throws Exception {
        var request =
                HttpRequest.newBuilder(URI.create("http://127.0.0.1:" + port + path))
                        .timeout(Duration.ofSeconds(5));
        if (token != null) {
            request.header("Authorization", "Bearer " + token);
        }
        return client.send(request.build(), HttpResponse.BodyHandlers.ofString());
    }

    private static void assertError(
            JsonMapper mapper, HttpResponse<String> response, int status, String code) {
        assertThat(response.statusCode()).isEqualTo(status);
        var body = mapper.readTree(response.body());
        assertThat(body.path("success").asBoolean()).isFalse();
        assertThat(body.path("error").path("code").asString()).isEqualTo(code);
    }

    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    @Import(TestEndpoints.class)
    public static class TestApplication {

        @Bean
        @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
        SecurityFilterChain servletChain(
                HttpSecurity http,
                ServletSecurityExceptionHandler securityExceptionHandler,
                JwtExtractor extractor,
                DukkaebiJwtAuthenticationConverter converter)
                throws Exception {
            return http.authorizeHttpRequests(auth ->
                            auth.requestMatchers("/articles/admin/**")
                                    .hasRole("ADMIN")
                                    .requestMatchers(HttpMethod.GET, "/articles/**")
                                    .permitAll()
                                    .anyRequest()
                                    .authenticated())
                    .oauth2ResourceServer(server ->
                            server.authenticationConverter(extractor)
                                    .jwt(jwt -> jwt.jwtAuthenticationConverter(converter))
                                    .authenticationEntryPoint(securityExceptionHandler)
                                    .accessDeniedHandler(securityExceptionHandler))
                    .build();
        }

        @Bean
        @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.REACTIVE)
        SecurityWebFilterChain reactiveChain(
                ServerHttpSecurity http,
                ReactiveSecurityExceptionHandler securityExceptionHandler,
                ReactiveJwtExtractor extractor,
                DukkaebiJwtAuthenticationConverter converter) {
            var adapter = new ReactiveJwtAuthenticationConverterAdapter(converter);
            return http.authorizeExchange(auth ->
                            auth.pathMatchers("/articles/admin/**")
                                    .hasRole("ADMIN")
                                    .pathMatchers(HttpMethod.GET, "/articles/**")
                                    .permitAll()
                                    .anyExchange()
                                    .authenticated())
                    .oauth2ResourceServer(server ->
                            server.bearerTokenConverter(extractor)
                                    .jwt(jwt -> jwt.jwtAuthenticationConverter(adapter))
                                    .authenticationEntryPoint(securityExceptionHandler)
                                    .accessDeniedHandler(securityExceptionHandler))
                    .build();
        }
    }

    @RestController
    public static class TestEndpoints {

        @GetMapping("/articles/news")
        public String readNews() {
            return "news";
        }

        @GetMapping(ADMIN_PATH)
        public JwtPrincipal stats(@AuthenticationPrincipal JwtPrincipal principal) {
            return principal;
        }
    }
}
