package com.ducami.common.security.autoconfigure;

import com.ducami.common.security.reactive.ReactiveJwtExtractor;
import com.ducami.common.security.reactive.ReactiveSecurityExceptionHandler;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import tools.jackson.databind.json.JsonMapper;

@AutoConfiguration(
        beforeName = {
            "org.springframework.boot.security.autoconfigure.web.reactive.ReactiveWebSecurityAutoConfiguration",
            "org.springframework.boot.security.autoconfigure.actuate.web.reactive.ReactiveManagementWebSecurityAutoConfiguration",
            "org.springframework.boot.security.oauth2.server.resource.autoconfigure.reactive.ReactiveOAuth2ResourceServerAutoConfiguration"
        })
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.REACTIVE)
@Import(JwtSecurityConfiguration.class)
public class ReactiveSecurityAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public ReactiveJwtExtractor reactiveJwtExtractor() {
        return new ReactiveJwtExtractor();
    }

    @Bean
    @ConditionalOnMissingBean
    public ReactiveSecurityExceptionHandler reactiveSecurityExceptionHandler(JsonMapper mapper) {
        return new ReactiveSecurityExceptionHandler(mapper);
    }
}
