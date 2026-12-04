package com.ducami.common.grpc.autoconfigure;

import com.ducami.common.grpc.exception.DomainGrpcExceptionHandler;
import io.grpc.BindableService;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

@AutoConfiguration(
        beforeName =
                "org.springframework.boot.grpc.server.autoconfigure.exception.GrpcExceptionHandlerAutoConfiguration")
@ConditionalOnBean(BindableService.class)
public class GrpcAutoConfiguration {

    @Bean
    @Order(Ordered.LOWEST_PRECEDENCE)
    @ConditionalOnMissingBean
    public DomainGrpcExceptionHandler domainGrpcExceptionHandler() {
        return new DomainGrpcExceptionHandler();
    }
}
