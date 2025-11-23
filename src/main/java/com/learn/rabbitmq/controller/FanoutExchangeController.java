package com.learn.rabbitmq.controller;

import com.learn.rabbitmq.dto.Notification;
import com.learn.rabbitmq.producer.FanoutExchangeProducer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/fanout")
public class FanoutExchangeController {

    private final FanoutExchangeProducer producer;

    public FanoutExchangeController(FanoutExchangeProducer producer) {
        this.producer = producer;
    }

    @PostMapping("/broadcast")
    public ResponseEntity<String> broadcastNotification(@RequestBody Notification notification) {
        producer.broadcastNotification(notification);
        return ResponseEntity.ok("Notification broadcasted to all queues");
    }
}

