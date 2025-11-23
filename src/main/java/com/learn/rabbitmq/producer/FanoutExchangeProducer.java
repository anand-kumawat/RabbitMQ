package com.learn.rabbitmq.producer;

import com.learn.rabbitmq.dto.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class FanoutExchangeProducer {

    private static final Logger LOGGER = LoggerFactory.getLogger(FanoutExchangeProducer.class);

    @Value("${rabbitmq.fanout.exchange.name}")
    private String fanoutExchange;

    private final RabbitTemplate rabbitTemplate;

    public FanoutExchangeProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void broadcastNotification(Notification notification) {
        LOGGER.info("Broadcasting notification to all queues: {}", notification);
        rabbitTemplate.convertAndSend(fanoutExchange, "", notification);
    }
}

