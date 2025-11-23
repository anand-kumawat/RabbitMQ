package com.learn.rabbitmq.consumer;

import com.learn.rabbitmq.dto.Notification;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class FanoutExchangeConsumer {

    private static final Logger LOGGER = LoggerFactory.getLogger(FanoutExchangeConsumer.class);

    @RabbitListener(queues = {"${rabbitmq.fanout.queue.email.name}"})
    public void consumeEmailNotification(Notification notification) {
        LOGGER.info("Email notification received: {}", notification);
        // Send email logic here
    }

    @RabbitListener(queues = {"${rabbitmq.fanout.queue.sms.name}"})
    public void consumeSMSNotification(Notification notification) {
        LOGGER.info("SMS notification received: {}", notification);
        // Send SMS logic here
    }

    @RabbitListener(queues = {"${rabbitmq.fanout.queue.notification.name}"})
    public void consumePushNotification(Notification notification) {
        LOGGER.info("Push notification received: {}", notification);
        // Send push notification logic here
    }
}

