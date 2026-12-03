package com.ducami.common.security.properties;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;
import org.springframework.http.HttpMethod;

public class SecurityPropertiesTest {

    @Test
    public void noEndpointConfiguration_usesEmptyLists() {
        var source = new MapConfigurationPropertySource();
        var properties =
                new Binder(source).bindOrCreate("dukkaebi.security", SecurityProperties.class);

        assertThat(properties.publicEndpoints()).isEmpty();
        assertThat(properties.roleEndpoints()).isEmpty();
    }

    @Test
    public void publicEndpointOnly_preservesHttpMethodAndDefaultsRoleList() {
        var source =
                new MapConfigurationPropertySource(
                        Map.of(
                                "dukkaebi.security.public-endpoints[0].method", "GET",
                                "dukkaebi.security.public-endpoints[0].path", "/api/v1/problems"));
        var properties =
                new Binder(source).bindOrCreate("dukkaebi.security", SecurityProperties.class);

        var endpoint = new SecurityProperties.PublicEndpoint(HttpMethod.GET, "/api/v1/problems");
        assertThat(properties.publicEndpoints()).containsExactly(endpoint);
        assertThat(properties.roleEndpoints()).isEmpty();
    }
}
