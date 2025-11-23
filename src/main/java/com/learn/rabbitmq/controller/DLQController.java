package com.learn.rabbitmq.controller;

import com.learn.rabbitmq.producer.DLQProducer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/dlq")
public class DLQController {

    private final DLQProducer producer;

    public DLQController(DLQProducer producer) {
        this.producer = producer;
    }

    @GetMapping("/test")
    public ResponseEntity<String> testDLQ(@RequestParam String message) {
        producer.sendMessageToDLQTest(message);
        return ResponseEntity.ok("Message sent to queue with DLQ configuration. " +
                "Add 'error' keyword to trigger rejection and DLQ routing.");
    }
}

