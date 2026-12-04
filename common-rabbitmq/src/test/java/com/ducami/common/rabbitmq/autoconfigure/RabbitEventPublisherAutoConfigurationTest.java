package com.ducami.common.rabbitmq.autoconfigure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.verifyNoMoreInteractions;

import com.ducami.common.rabbitmq.publisher.RabbitEventListener;
import com.ducami.common.rabbitmq.publisher.RabbitEventPublisher;
import com.ducami.contracts.event.EventSchema;
import com.ducami.contracts.user.v1.UserUpdate;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.boot.amqp.autoconfigure.RabbitAutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.boot.transaction.autoconfigure.TransactionAutoConfiguration;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.AbstractPlatformTransactionManager;
import org.springframework.transaction.support.DefaultTransactionStatus;
import org.springframework.transaction.support.TransactionTemplate;

public class RabbitEventPublisherAutoConfigurationTest {

    private final ApplicationContextRunner contextRunner =
            new ApplicationContextRunner()
                    .withConfiguration(
                            AutoConfigurations.of(
                                    RabbitMqAutoConfiguration.class,
                                    RabbitAutoConfiguration.class,
                                    RabbitEventPublisherAutoConfiguration.class,
                                    TransactionAutoConfiguration.class));

    @Test
    public void registersPublisherAndJsonConverterWithBootTemplate() {
        contextRunner.run(context -> {
            assertThat(context).hasSingleBean(RabbitEventPublisher.class);
            assertThat(context).doesNotHaveBean(RabbitEventListener.class);
            assertThat(context.getBean(RabbitTemplate.class).getMessageConverter())
                    .isInstanceOf(JacksonJsonMessageConverter.class);
        });
    }

    @Test
    public void skipsListenerWhenTransactionManagementIsUnavailable() {
        contextRunner
                .withInitializer(context -> context.getEnvironment().setActiveProfiles("rabbitmq"))
                .run(context -> assertThat(context).doesNotHaveBean(RabbitEventListener.class));
    }

    @Test
    public void forwardsEventSchemasOnlyAfterCommit() {
        var publisher = mock(RabbitEventPublisher.class);
        contextRunner
                .withInitializer(context -> context.getEnvironment().setActiveProfiles("rabbitmq"))
                .withBean(PlatformTransactionManager.class, TestTransactionManager::new)
                .withBean(RabbitEventPublisher.class, () -> publisher)
                .run(context -> {
                    assertThat(context).hasSingleBean(RabbitEventListener.class);
                    var transactions = context.getBean(TransactionTemplate.class);
                    var userUpdate = new UserUpdate(42, "두깨비");
                    var anotherEvent = new TestEvent("test.updated", 2);

                    context.publishEvent(new UserUpdate(1, "트랜잭션 없음"));
                    transactions.executeWithoutResult(status -> {
                        context.publishEvent(new UserUpdate(2, "롤백"));
                        status.setRollbackOnly();
                    });
                    transactions.executeWithoutResult(status -> {
                        context.publishEvent(userUpdate);
                        context.publishEvent(anotherEvent);
                        verifyNoInteractions(publisher);
                    });

                    verify(publisher).publish(userUpdate);
                    verify(publisher).publish(anotherEvent);
                    verifyNoMoreInteractions(publisher);
                });
    }

    private record TestEvent(String eventType, int version) implements EventSchema {}

    private static class TestTransactionManager extends AbstractPlatformTransactionManager {

        @Override
        protected Object doGetTransaction() {
            return new Object();
        }

        @Override
        protected void doBegin(Object transaction, TransactionDefinition definition) {}

        @Override
        protected void doCommit(DefaultTransactionStatus status) {}

        @Override
        protected void doRollback(DefaultTransactionStatus status) {}
    }
}
