package com.ducami.common.web.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;

import com.ducami.common.core.exception.CommonStatusCode;
import com.ducami.common.core.exception.DomainException;
import com.ducami.common.web.exception.GlobalExceptionHandler;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;

public class WebAutoConfigurationTest {

    private final WebApplicationContextRunner contextRunner =
            new WebApplicationContextRunner()
                    .withConfiguration(AutoConfigurations.of(WebAutoConfiguration.class));

    @Test
    public void defaultClock_isRegisteredWithExceptionHandler() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(Clock.class);
            assertThat(context.getBean(Clock.class)).isEqualTo(Clock.systemUTC());
            assertThat(context).hasSingleBean(GlobalExceptionHandler.class);
        });
    }

    @Test
    public void serviceClock_suppliesErrorTimestamp() {
        Instant now = Instant.parse("2026-12-01T00:00:00Z");
        Clock serviceClock = Clock.fixed(now, ZoneOffset.UTC);
        var customClockContext = contextRunner.withBean(Clock.class, () -> serviceClock);

        customClockContext.run(context -> {
            assertThat(context).hasSingleBean(Clock.class);
            assertThat(context.getBean(Clock.class)).isSameAs(serviceClock);
            var handler = context.getBean(GlobalExceptionHandler.class);
            var exception = DomainException.of(CommonStatusCode.NOT_FOUND);
            var body = handler.handleDomainException(exception).getBody();
            assertThat(body).isNotNull();
            assertThat(body.error()).isNotNull();
            assertThat(body.error().timestamp()).isEqualTo(now);
        });
    }
}
