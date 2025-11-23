package com.learn.rabbitmq.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class PriorityQueueConsumer {

    private static final Logger LOGGER = LoggerFactory.getLogger(PriorityQueueConsumer.class);

    @RabbitListener(queues = {"${rabbitmq.priority.queue.name}"})
    public void consumePriorityMessage(String message) {
        LOGGER.info("Priority message received: {}", message);
        // Process based on priority
    }
}

