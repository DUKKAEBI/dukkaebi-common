package com.ducami.common.rabbitmq.autoconfigure;

import com.ducami.common.rabbitmq.publisher.RabbitEventListener;
import com.ducami.common.rabbitmq.publisher.RabbitEventPublisher;
import java.time.Clock;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.amqp.autoconfigure.RabbitAutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnSingleCandidate;
import org.springframework.boot.transaction.autoconfigure.TransactionAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.transaction.event.TransactionalEventListenerFactory;

@AutoConfiguration(
        after = {
            RabbitMqAutoConfiguration.class,
            RabbitAutoConfiguration.class,
            TransactionAutoConfiguration.class
        })
@ConditionalOnSingleCandidate(RabbitTemplate.class)
public class RabbitEventPublisherAutoConfiguration {

    @Bean
    @ConditionalOnMissingBean
    public RabbitEventPublisher rabbitEventPublisher(
            RabbitTemplate rabbitTemplate,
            @Qualifier("dukkaebiEventsExchange") TopicExchange exchange,
            ObjectProvider<Clock> clocks) {
        return new RabbitEventPublisher(
                rabbitTemplate, exchange.getName(), clocks.getIfAvailable(Clock::systemUTC));
    }

    @Bean
    @Profile("rabbitmq")
    @ConditionalOnBean(TransactionalEventListenerFactory.class)
    @ConditionalOnMissingBean
    public RabbitEventListener rabbitEventListener(RabbitEventPublisher publisher) {
        return new RabbitEventListener(publisher);
    }
}
