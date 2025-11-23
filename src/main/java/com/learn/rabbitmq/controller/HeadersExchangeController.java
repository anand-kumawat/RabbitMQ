package com.learn.rabbitmq.controller;

import com.learn.rabbitmq.dto.Document;
import com.learn.rabbitmq.producer.HeadersExchangeProducer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/headers")
public class HeadersExchangeController {

    private final HeadersExchangeProducer producer;

    public HeadersExchangeController(HeadersExchangeProducer producer) {
        this.producer = producer;
    }

    @PostMapping("/document")
    public ResponseEntity<String> publishDocument(@RequestBody Document document) {
        producer.sendDocument(document);
        return ResponseEntity.ok("Document published with headers to exchange");
    }
}

