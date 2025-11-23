package com.learn.rabbitmq.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Notification {
    private String notificationId;
    private String userId;
    private String message;
    private String type;
    private Long timestamp;
}

