package com.learn.rabbitmq.controller;

import com.learn.rabbitmq.dto.Order;
import com.learn.rabbitmq.dto.Payment;
import com.learn.rabbitmq.producer.DirectExchangeProducer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/direct")
public class DirectExchangeController {

    private final DirectExchangeProducer producer;

    public DirectExchangeController(DirectExchangeProducer producer) {
        this.producer = producer;
    }

    @PostMapping("/order")
    public ResponseEntity<String> publishOrder(@RequestBody Order order) {
        producer.sendOrder(order);
        return ResponseEntity.ok("Order published to direct exchange");
    }

    @PostMapping("/payment")
    public ResponseEntity<String> publishPayment(@RequestBody Payment payment) {
        producer.sendPayment(payment);
        return ResponseEntity.ok("Payment published to direct exchange");
    }
}

