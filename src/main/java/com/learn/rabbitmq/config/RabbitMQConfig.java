package com.learn.rabbitmq.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.HashMap;
import java.util.Map;

@Configuration
public class RabbitMQConfig {

    // Topic Exchange Properties
    @Value("${rabbitmq.queue.name}")
    private String queue;

    @Value("${rabbitmq.queue.json.name}")
    private String jsonQueue;

    @Value("${rabbitmq.exchange.name}")
    private String exchange;

    @Value("${rabbitmq.routing.key}")
    private String routingKey;

    @Value("${rabbitmq.routing.json.key}")
    private String jsonRoutingKey;

    // Direct Exchange Properties
    @Value("${rabbitmq.direct.exchange.name}")
    private String directExchange;

    @Value("${rabbitmq.direct.queue.order.name}")
    private String orderQueue;

    @Value("${rabbitmq.direct.queue.payment.name}")
    private String paymentQueue;

    @Value("${rabbitmq.direct.routing.order.key}")
    private String orderRoutingKey;

    @Value("${rabbitmq.direct.routing.payment.key}")
    private String paymentRoutingKey;

    // Fanout Exchange Properties
    @Value("${rabbitmq.fanout.exchange.name}")
    private String fanoutExchange;

    @Value("${rabbitmq.fanout.queue.email.name}")
    private String emailQueue;

    @Value("${rabbitmq.fanout.queue.sms.name}")
    private String smsQueue;

    @Value("${rabbitmq.fanout.queue.notification.name}")
    private String notificationQueue;

    // Headers Exchange Properties
    @Value("${rabbitmq.headers.exchange.name}")
    private String headersExchange;

    @Value("${rabbitmq.headers.queue.pdf.name}")
    private String pdfQueue;

    @Value("${rabbitmq.headers.queue.image.name}")
    private String imageQueue;

    // Dead Letter Queue Properties
    @Value("${rabbitmq.dlq.exchange.name}")
    private String dlqExchange;

    @Value("${rabbitmq.dlq.queue.name}")
    private String dlqQueue;

    @Value("${rabbitmq.dlq.routing.key}")
    private String dlqRoutingKey;

    // Priority Queue Properties
    @Value("${rabbitmq.priority.queue.name}")
    private String priorityQueue;

    @Value("${rabbitmq.priority.exchange.name}")
    private String priorityExchange;

    @Value("${rabbitmq.priority.routing.key}")
    private String priorityRoutingKey;

    // TTL Properties
    @Value("${rabbitmq.ttl.queue.name}")
    private String ttlQueue;

    @Value("${rabbitmq.ttl.exchange.name}")
    private String ttlExchange;

    @Value("${rabbitmq.ttl.routing.key}")
    private String ttlRoutingKey;

    @Value("${rabbitmq.ttl.message.time}")
    private Integer ttlMessageTime;

    // Delayed Queue Properties
    @Value("${rabbitmq.delayed.queue.name}")
    private String delayedQueue;

    @Value("${rabbitmq.delayed.exchange.name}")
    private String delayedExchange;

    @Value("${rabbitmq.delayed.routing.key}")
    private String delayedRoutingKey;

    // RPC Properties
    @Value("${rabbitmq.rpc.queue.name}")
    private String rpcQueue;

    @Value("${rabbitmq.rpc.exchange.name}")
    private String rpcExchange;

    @Value("${rabbitmq.rpc.routing.key}")
    private String rpcRoutingKey;

    // ============= TOPIC EXCHANGE CONFIGURATION =============
    @Bean
    public Queue queue() {
        return new Queue(queue, true);
    }

    @Bean
    public Queue jsonQueue() {
        return new Queue(jsonQueue, true);
    }

    @Bean
    public TopicExchange topicExchange() {
        return new TopicExchange(exchange);
    }

    @Bean
    public Binding binding() {
        return BindingBuilder.bind(queue())
                .to(topicExchange())
                .with(routingKey);
    }

    @Bean
    public Binding jsonBinding() {
        return BindingBuilder.bind(jsonQueue())
                .to(topicExchange())
                .with(jsonRoutingKey);
    }

    // ============= DIRECT EXCHANGE CONFIGURATION =============
    @Bean
    public DirectExchange directExchange() {
        return new DirectExchange(directExchange);
    }

    @Bean
    public Queue orderQueue() {
        return new Queue(orderQueue, true);
    }

    @Bean
    public Queue paymentQueue() {
        return new Queue(paymentQueue, true);
    }

    @Bean
    public Binding orderBinding() {
        return BindingBuilder.bind(orderQueue())
                .to(directExchange())
                .with(orderRoutingKey);
    }

    @Bean
    public Binding paymentBinding() {
        return BindingBuilder.bind(paymentQueue())
                .to(directExchange())
                .with(paymentRoutingKey);
    }

    // ============= FANOUT EXCHANGE CONFIGURATION =============
    @Bean
    public FanoutExchange fanoutExchange() {
        return new FanoutExchange(fanoutExchange);
    }

    @Bean
    public Queue emailQueue() {
        return new Queue(emailQueue, true);
    }

    @Bean
    public Queue smsQueue() {
        return new Queue(smsQueue, true);
    }

    @Bean
    public Queue notificationQueue() {
        return new Queue(notificationQueue, true);
    }

    @Bean
    public Binding emailBinding() {
        return BindingBuilder.bind(emailQueue())
                .to(fanoutExchange());
    }

    @Bean
    public Binding smsBinding() {
        return BindingBuilder.bind(smsQueue())
                .to(fanoutExchange());
    }

    @Bean
    public Binding notificationBinding() {
        return BindingBuilder.bind(notificationQueue())
                .to(fanoutExchange());
    }

    // ============= HEADERS EXCHANGE CONFIGURATION =============
    @Bean
    public HeadersExchange headersExchange() {
        return new HeadersExchange(headersExchange);
    }

    @Bean
    public Queue pdfQueue() {
        return new Queue(pdfQueue, true);
    }

    @Bean
    public Queue imageQueue() {
        return new Queue(imageQueue, true);
    }

    @Bean
    public Binding pdfBinding() {
        Map<String, Object> headers = new HashMap<>();
        headers.put("format", "pdf");
        headers.put("type", "document");
        return BindingBuilder.bind(pdfQueue())
                .to(headersExchange())
                .whereAll(headers).match();
    }

    @Bean
    public Binding imageBinding() {
        Map<String, Object> headers = new HashMap<>();
        headers.put("format", "image");
        return BindingBuilder.bind(imageQueue())
                .to(headersExchange())
                .where("format").matches("image");
    }

    // ============= DEAD LETTER QUEUE CONFIGURATION =============
    @Bean
    public DirectExchange dlqExchange() {
        return new DirectExchange(dlqExchange);
    }

    @Bean
    public Queue dlqQueue() {
        return QueueBuilder.durable(dlqQueue).build();
    }

    @Bean
    public Binding dlqBinding() {
        return BindingBuilder.bind(dlqQueue())
                .to(dlqExchange())
                .with(dlqRoutingKey);
    }

    @Bean
    public Queue queueWithDLQ() {
        return QueueBuilder.durable("queueWithDLQ")
                .withArgument("x-dead-letter-exchange", dlqExchange)
                .withArgument("x-dead-letter-routing-key", dlqRoutingKey)
                .withArgument("x-message-ttl", 10000)
                .build();
    }

    @Bean
    public Binding queueWithDLQBinding() {
        return BindingBuilder.bind(queueWithDLQ())
                .to(topicExchange())
                .with("dlq.test");
    }

    // ============= PRIORITY QUEUE CONFIGURATION =============
    @Bean
    public DirectExchange priorityExchange() {
        return new DirectExchange(priorityExchange);
    }

    @Bean
    public Queue priorityQueue() {
        return QueueBuilder.durable(priorityQueue)
                .maxPriority(10)
                .build();
    }

    @Bean
    public Binding priorityBinding() {
        return BindingBuilder.bind(priorityQueue())
                .to(priorityExchange())
                .with(priorityRoutingKey);
    }

    // ============= TTL QUEUE CONFIGURATION =============
    @Bean
    public DirectExchange ttlExchange() {
        return new DirectExchange(ttlExchange);
    }

    @Bean
    public Queue ttlQueue() {
        return QueueBuilder.durable(ttlQueue)
                .ttl(ttlMessageTime)
                .build();
    }

    @Bean
    public Binding ttlBinding() {
        return BindingBuilder.bind(ttlQueue())
                .to(ttlExchange())
                .with(ttlRoutingKey);
    }

    // ============= DELAYED QUEUE CONFIGURATION =============
    @Bean
    public DirectExchange delayedExchange() {
        return new DirectExchange(delayedExchange);
    }

    @Bean
    public Queue delayedQueue() {
        return QueueBuilder.durable(delayedQueue).build();
    }

    @Bean
    public Binding delayedBinding() {
        return BindingBuilder.bind(delayedQueue())
                .to(delayedExchange())
                .with(delayedRoutingKey);
    }

    // ============= RPC CONFIGURATION =============
    @Bean
    public DirectExchange rpcExchange() {
        return new DirectExchange(rpcExchange);
    }

    @Bean
    public Queue rpcQueue() {
        return new Queue(rpcQueue, true);
    }

    @Bean
    public Binding rpcBinding() {
        return BindingBuilder.bind(rpcQueue())
                .to(rpcExchange())
                .with(rpcRoutingKey);
    }

    // ============= COMMON CONFIGURATION =============
    @Bean
    public MessageConverter messageConverter() {
        return new Jackson2JsonMessageConverter();
    }

    @Bean
    public AmqpTemplate amqpTemplate(ConnectionFactory connectionFactory) {
        RabbitTemplate rabbitTemplate = new RabbitTemplate(connectionFactory);
        rabbitTemplate.setMessageConverter(messageConverter());
        return rabbitTemplate;
    }
}

