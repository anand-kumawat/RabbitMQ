package com.learn.rabbitmq.controller;

import com.learn.rabbitmq.producer.DelayedMessageProducer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/delayed")
public class DelayedMessageController {

    private final DelayedMessageProducer producer;

    public DelayedMessageController(DelayedMessageProducer producer) {
        this.producer = producer;
    }

    @GetMapping("/send")
    public ResponseEntity<String> sendDelayedMessage(
            @RequestParam String message,
            @RequestParam(defaultValue = "5000") long delayMs) {

        producer.sendDelayedMessage(message, delayMs);
        return ResponseEntity.ok("Message scheduled with delay: " + delayMs + "ms");
    }
}

