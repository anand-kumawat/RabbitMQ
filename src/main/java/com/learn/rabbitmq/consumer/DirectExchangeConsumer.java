package com.learn.rabbitmq.consumer;

import com.learn.rabbitmq.dto.Order;
import com.learn.rabbitmq.dto.Payment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class DirectExchangeConsumer {

    private static final Logger LOGGER = LoggerFactory.getLogger(DirectExchangeConsumer.class);

    @RabbitListener(queues = {"${rabbitmq.direct.queue.order.name}"})
    public void consumeOrder(Order order) {
        LOGGER.info("Order received from direct exchange: {}", order);
        // Process order logic here
    }

    @RabbitListener(queues = {"${rabbitmq.direct.queue.payment.name}"})
    public void consumePayment(Payment payment) {
        LOGGER.info("Payment received from direct exchange: {}", payment);
        // Process payment logic here
    }
}

