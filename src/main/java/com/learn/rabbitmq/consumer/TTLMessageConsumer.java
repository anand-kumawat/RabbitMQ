package com.learn.rabbitmq.consumer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class TTLMessageConsumer {

    private static final Logger LOGGER = LoggerFactory.getLogger(TTLMessageConsumer.class);

    @RabbitListener(queues = {"${rabbitmq.ttl.queue.name}"})
    public void consumeTTLMessage(String message) {
        LOGGER.info("TTL message received before expiration: {}", message);
        // Process message within TTL window
    }
}

