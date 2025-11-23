package com.learn.rabbitmq.consumer;

import com.rabbitmq.client.Channel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.io.IOException;

@Service
public class ManualAckConsumer {

    private static final Logger LOGGER = LoggerFactory.getLogger(ManualAckConsumer.class);

    @RabbitListener(queues = "queueWithDLQ", ackMode = "MANUAL")
    public void consumeWithManualAck(String messageContent, Message message, Channel channel) throws IOException {
        try {
            LOGGER.info("Processing message with manual acknowledgment: {}", messageContent);

            // Simulate processing
            if (messageContent.contains("error")) {
                LOGGER.error("Error processing message, rejecting: {}", messageContent);
                // Reject and don't requeue - will go to DLQ
                channel.basicReject(message.getMessageProperties().getDeliveryTag(), false);
            } else {
                LOGGER.info("Message processed successfully: {}", messageContent);
                // Acknowledge the message
                channel.basicAck(message.getMessageProperties().getDeliveryTag(), false);
            }
        } catch (Exception e) {
            LOGGER.error("Exception processing message: {}", e.getMessage());
            // Negative acknowledgment - don't requeue, send to DLQ
            channel.basicNack(message.getMessageProperties().getDeliveryTag(), false, false);
        }
    }
}

