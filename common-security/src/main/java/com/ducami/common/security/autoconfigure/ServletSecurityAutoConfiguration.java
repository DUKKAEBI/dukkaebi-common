package com.ducami.common.security.autoconfigure;

import com.ducami.common.security.servlet.JwtExtractor;
import com.ducami.common.security.servlet.ServletSecurityExceptionHandler;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import tools.jackson.databind.json.JsonMapper;

@AutoConfiguration(
        beforeName = {
            "org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration",
            "org.springframework.boot.security.autoconfigure.actuate.web.servlet.ManagementWebSecurityAutoConfiguration",
            "org.springframework.boot.security.oauth2.server.resource.autoconfigure.servlet.OAuth2ResourceServerAutoConfiguration"
        })
@ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
@Import(JwtSecurityConfiguration.class)
public class ServletSecurityAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public JwtExtractor jwtExtractor() {
        return new JwtExtractor();
    }

    @Bean
    @ConditionalOnMissingBean
    public ServletSecurityExceptionHandler servletSecurityExceptionHandler(JsonMapper mapper) {
        return new ServletSecurityExceptionHandler(mapper);
    }
}
