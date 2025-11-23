package com.learn.rabbitmq.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class DeadLetterQueueConsumer {

    private static final Logger LOGGER = LoggerFactory.getLogger(DeadLetterQueueConsumer.class);

    @RabbitListener(queues = {"${rabbitmq.dlq.queue.name}"})
    public void consumeDeadLetter(String message) {
        LOGGER.warn("Dead letter message received (failed processing or TTL expired): {}", message);
        // Handle failed messages - log, store in DB, alert admins, etc.
    }
}

