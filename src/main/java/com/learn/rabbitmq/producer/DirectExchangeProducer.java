package com.learn.rabbitmq.producer;

import com.learn.rabbitmq.dto.Order;
import com.learn.rabbitmq.dto.Payment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class DirectExchangeProducer {

    private static final Logger LOGGER = LoggerFactory.getLogger(DirectExchangeProducer.class);

    @Value("${rabbitmq.direct.exchange.name}")
    private String directExchange;

    @Value("${rabbitmq.direct.routing.order.key}")
    private String orderRoutingKey;

    @Value("${rabbitmq.direct.routing.payment.key}")
    private String paymentRoutingKey;

    private final RabbitTemplate rabbitTemplate;

    public DirectExchangeProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendOrder(Order order) {
        LOGGER.info("Sending order to direct exchange: {}", order);
        rabbitTemplate.convertAndSend(directExchange, orderRoutingKey, order);
    }

    public void sendPayment(Payment payment) {
        LOGGER.info("Sending payment to direct exchange: {}", payment);
        rabbitTemplate.convertAndSend(directExchange, paymentRoutingKey, payment);
    }
}

