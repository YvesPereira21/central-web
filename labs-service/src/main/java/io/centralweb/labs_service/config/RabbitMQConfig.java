package io.centralweb.labs_service.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import tools.jackson.databind.json.JsonMapper;

@Configuration
public class RabbitMQConfig {

    @Value("${app.rabbitmq.exchange}")
    private String exchangeName;

    @Value("${app.rabbitmq.queue}")
    private String queueName;

    @Value("${app.rabbitmq.routing-key}")
    private String routingKey;

    @Bean
    public MessageConverter jsonMessageConverter(JsonMapper jsonMapper) {
        return new JacksonJsonMessageConverter(jsonMapper);
    }

    @Bean
    public DirectExchange directExchange() {
        return ExchangeBuilder.directExchange(exchangeName)
                .durable(true)
                .build();
    }

    @Bean
    public Queue exerciseCompletedQueue() {
        return QueueBuilder.durable(queueName).build();
    }

    @Bean
    public Binding exerciseCompletedBinding(Queue exerciseCompletedQueue, DirectExchange directExchange) {
        return BindingBuilder.bind(exerciseCompletedQueue)
                .to(directExchange)
                .with(routingKey);
    }
}
