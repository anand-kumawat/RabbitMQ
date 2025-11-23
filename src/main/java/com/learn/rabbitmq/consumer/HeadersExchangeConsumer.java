package com.learn.rabbitmq.consumer;

import com.learn.rabbitmq.dto.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
public class HeadersExchangeConsumer {

    private static final Logger LOGGER = LoggerFactory.getLogger(HeadersExchangeConsumer.class);

    @RabbitListener(queues = {"${rabbitmq.headers.queue.pdf.name}"})
    public void consumePdfDocument(Document document) {
        LOGGER.info("PDF document received: {}", document.getFilename());
        // Process PDF document logic here
    }

    @RabbitListener(queues = {"${rabbitmq.headers.queue.image.name}"})
    public void consumeImageDocument(Document document) {
        LOGGER.info("Image document received: {}", document.getFilename());
        // Process image document logic here
    }
}

