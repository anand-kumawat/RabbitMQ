package com.learn.rabbitmq.producer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class DLQProducer {

    private static final Logger LOGGER = LoggerFactory.getLogger(DLQProducer.class);

    @Value("${rabbitmq.exchange.name}")
    private String exchange;

    private final RabbitTemplate rabbitTemplate;

    public DLQProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendMessageToDLQTest(String message) {
        LOGGER.info("Sending message to queue with DLQ configuration: {}", message);
        rabbitTemplate.convertAndSend(exchange, "dlq.test", message);
    }
}

