package com.learn.rabbitmq.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Document {
    private String documentId;
    private String filename;
    private String format;
    private String type;
    private byte[] content;
}

