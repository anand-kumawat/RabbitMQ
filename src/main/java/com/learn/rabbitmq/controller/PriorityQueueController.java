package com.learn.rabbitmq.controller;

import com.learn.rabbitmq.producer.PriorityQueueProducer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/priority")
public class PriorityQueueController {

    private final PriorityQueueProducer producer;

    public PriorityQueueController(PriorityQueueProducer producer) {
        this.producer = producer;
    }

    @GetMapping("/send")
    public ResponseEntity<String> sendPriorityMessage(
            @RequestParam String message,
            @RequestParam(defaultValue = "5") int priority) {

        if (priority < 0 || priority > 10) {
            return ResponseEntity.badRequest().body("Priority must be between 0 and 10");
        }

        producer.sendMessageWithPriority(message, priority);
        return ResponseEntity.ok("Message sent with priority: " + priority);
    }
}

