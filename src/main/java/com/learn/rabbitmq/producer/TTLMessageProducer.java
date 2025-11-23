package com.learn.rabbitmq.producer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class TTLMessageProducer {

    private static final Logger LOGGER = LoggerFactory.getLogger(TTLMessageProducer.class);

    @Value("${rabbitmq.ttl.exchange.name}")
    private String ttlExchange;

    @Value("${rabbitmq.ttl.routing.key}")
    private String ttlRoutingKey;

    private final RabbitTemplate rabbitTemplate;

    public TTLMessageProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendMessageWithTTL(String message, Long ttl) {
        LOGGER.info("Sending message with TTL {}ms: {}", ttl, message);

        rabbitTemplate.convertAndSend(ttlExchange, ttlRoutingKey, message, msg -> {
            if (ttl != null) {
                msg.getMessageProperties().setExpiration(String.valueOf(ttl));
            }
            return msg;
        });
    }

    public void sendMessage(String message) {
        sendMessageWithTTL(message, null);
    }
}

