package com.ducami.common.rabbitmq.autoconfigure;

import org.springframework.amqp.core.TopicExchange;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.context.annotation.Bean;

@AutoConfiguration(
        beforeName = "org.springframework.boot.amqp.autoconfigure.RabbitAutoConfiguration")
public class RabbitMqAutoConfiguration {

    public static final String EVENTS_EXCHANGE = "dukkaebi.events";

    @Bean
    @ConditionalOnMissingBean(name = "dukkaebiEventsExchange")
    public TopicExchange dukkaebiEventsExchange() {
        return new TopicExchange(EVENTS_EXCHANGE);
    }

    @Bean
    @ConditionalOnMissingBean(MessageConverter.class)
    public JacksonJsonMessageConverter rabbitJsonMessageConverter() {
        return new JacksonJsonMessageConverter();
    }
}
