package com.learn.rabbitmq.producer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class DelayedMessageProducer {

    private static final Logger LOGGER = LoggerFactory.getLogger(DelayedMessageProducer.class);

    @Value("${rabbitmq.delayed.exchange.name}")
    private String delayedExchange;

    @Value("${rabbitmq.delayed.routing.key}")
    private String delayedRoutingKey;

    private final RabbitTemplate rabbitTemplate;

    public DelayedMessageProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendDelayedMessage(String message, long delayInMillis) {
        LOGGER.info("Sending delayed message ({}ms delay): {}", delayInMillis, message);

        // Using TTL-based delay approach (message sent to intermediate queue)
        rabbitTemplate.convertAndSend(delayedExchange, delayedRoutingKey, message, msg -> {
            msg.getMessageProperties().setExpiration(String.valueOf(delayInMillis));
            return msg;
        });
    }
}

