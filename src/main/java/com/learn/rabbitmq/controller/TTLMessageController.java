package com.learn.rabbitmq.controller;

import com.learn.rabbitmq.producer.TTLMessageProducer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/ttl")
public class TTLMessageController {

    private final TTLMessageProducer producer;

    public TTLMessageController(TTLMessageProducer producer) {
        this.producer = producer;
    }

    @GetMapping("/send")
    public ResponseEntity<String> sendTTLMessage(
            @RequestParam String message,
            @RequestParam(required = false) Long ttl) {

        producer.sendMessageWithTTL(message, ttl);
        return ResponseEntity.ok("Message sent with TTL: " + (ttl != null ? ttl + "ms" : "queue default"));
    }
}

