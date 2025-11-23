package com.learn.rabbitmq.producer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class PriorityQueueProducer {

    private static final Logger LOGGER = LoggerFactory.getLogger(PriorityQueueProducer.class);

    @Value("${rabbitmq.priority.exchange.name}")
    private String priorityExchange;

    @Value("${rabbitmq.priority.routing.key}")
    private String priorityRoutingKey;

    private final RabbitTemplate rabbitTemplate;

    public PriorityQueueProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendMessageWithPriority(String message, int priority) {
        LOGGER.info("Sending message with priority {}: {}", priority, message);

        rabbitTemplate.convertAndSend(priorityExchange, priorityRoutingKey, message, msg -> {
            msg.getMessageProperties().setPriority(priority);
            return msg;
        });
    }
}

