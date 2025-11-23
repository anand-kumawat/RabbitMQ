package com.learn.rabbitmq.producer;

import com.learn.rabbitmq.dto.Document;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageBuilder;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class HeadersExchangeProducer {

    private static final Logger LOGGER = LoggerFactory.getLogger(HeadersExchangeProducer.class);

    @Value("${rabbitmq.headers.exchange.name}")
    private String headersExchange;

    private final RabbitTemplate rabbitTemplate;
    private final MessageConverter messageConverter;

    public HeadersExchangeProducer(RabbitTemplate rabbitTemplate, MessageConverter messageConverter) {
        this.rabbitTemplate = rabbitTemplate;
        this.messageConverter = messageConverter;
    }

    public void sendDocument(Document document) {
        LOGGER.info("Sending document with headers: format={}, type={}", document.getFormat(), document.getType());

        MessageProperties properties = new MessageProperties();
        properties.setHeader("format", document.getFormat());
        properties.setHeader("type", document.getType());

        Message message = messageConverter.toMessage(document, properties);
        rabbitTemplate.send(headersExchange, "", message);
    }
}

