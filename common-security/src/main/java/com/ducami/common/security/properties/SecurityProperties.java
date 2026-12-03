package com.ducami.common.security.properties;

import java.util.List;
import java.util.Objects;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.http.HttpMethod;

@ConfigurationProperties(prefix = "dukkaebi.security")
public record SecurityProperties(
        List<PublicEndpoint> publicEndpoints,
        List<RoleEndpoint> roleEndpoints
) {

    public SecurityProperties {
        publicEndpoints = publicEndpoints == null ? List.of() : List.copyOf(publicEndpoints);
        roleEndpoints = roleEndpoints == null ? List.of() : List.copyOf(roleEndpoints);
    }

    public record PublicEndpoint(
            HttpMethod method,
            String path
    ) {

        public PublicEndpoint {
            Objects.requireNonNull(method, "A public endpoint requires an HTTP method");
            validatePath(path);
            if (path.startsWith("/*") || path.startsWith("/{")) {
                throw new IllegalArgumentException("Public endpoints need an explicit path prefix");
            }
        }
    }

    public record RoleEndpoint(
            HttpMethod method,
            String path,
            List<String> roles
    ) {

        public RoleEndpoint {
            validatePath(path);
            if (roles == null
                    || roles.isEmpty()
                    || roles.stream()
                            .anyMatch(role ->
                                    !role.matches("[A-Z][A-Z0-9_]*") || role.startsWith("ROLE_"))) {
                throw new IllegalArgumentException(
                        "Role endpoints require role names without the ROLE_ prefix");
            }
        }
    }

    private static void validatePath(String path) {
        if (path == null || !path.startsWith("/") || path.indexOf(' ') >= 0) {
            throw new IllegalArgumentException("An endpoint path must begin with /");
        }
    }
}
