package com.learn.rabbitmq.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class DelayedMessageConsumer {

    private static final Logger LOGGER = LoggerFactory.getLogger(DelayedMessageConsumer.class);

    @RabbitListener(queues = {"${rabbitmq.delayed.queue.name}"})
    public void consumeDelayedMessage(String message) {
        LOGGER.info("Delayed message received after delay period: {}", message);
        // Process delayed message
    }
}

