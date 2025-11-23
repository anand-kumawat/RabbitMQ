# Error Handling and Reliability in RabbitMQ

## Overview
This document covers error handling strategies, reliability patterns, and best practices for production-grade RabbitMQ implementations.

---

## 1. Dead Letter Queue (DLQ)

### What is a DLQ?
A Dead Letter Queue captures messages that cannot be processed successfully. It's a safety net for failed messages.

### When Messages Go to DLQ?
1. **Message Rejected**: Consumer explicitly rejects (NACK/REJECT with requeue=false)
2. **TTL Expired**: Message not consumed within time limit
3. **Queue Length Exceeded**: Queue reaches max length (if configured)
4. **Max Delivery Attempts**: After retry limit exceeded

### Configuration in This Project
```java
Queue queueWithDLQ = QueueBuilder.durable("queueWithDLQ")
    .withArgument("x-dead-letter-exchange", dlqExchange)
    .withArgument("x-dead-letter-routing-key", dlqRoutingKey)
    .withArgument("x-message-ttl", 10000) // 10 seconds
    .build();
```

### DLQ Consumer Strategy
```java
@RabbitListener(queues = {"${rabbitmq.dlq.queue.name}"})
public void consumeDeadLetter(String message) {
    // Options for handling dead letters:
    // 1. Log for manual investigation
    // 2. Store in database for analysis
    // 3. Alert operations team
    // 4. Attempt alternative processing
    // 5. Archive for audit
}
```

### Best Practices
- ✅ Always configure DLQ for production queues
- ✅ Monitor DLQ size - high count indicates problems
- ✅ Set up alerts when DLQ receives messages
- ✅ Implement DLQ analysis/replay mechanism
- ✅ Add metadata (timestamp, error reason) to dead letters

---

## 2. Message Acknowledgment

### Auto Acknowledgment (Default)
```properties
spring.rabbitmq.listener.simple.acknowledge-mode=auto
```
- Message acknowledged automatically after listener method returns
- Simple but risky - failure after processing but before ACK loses message
- Use only for non-critical, idempotent operations

### Manual Acknowledgment (Recommended)
```properties
spring.rabbitmq.listener.simple.acknowledge-mode=manual
```

#### Implementation
```java
@RabbitListener(queues = "queueWithDLQ", ackMode = "MANUAL")
public void consumeWithManualAck(String message, Message msg, Channel channel) throws IOException {
    try {
        // Process message
        processMessage(message);
        
        // Success - acknowledge
        channel.basicAck(msg.getMessageProperties().getDeliveryTag(), false);
        
    } catch (RecoverableException e) {
        // Temporary failure - requeue for retry
        channel.basicNack(msg.getMessageProperties().getDeliveryTag(), false, true);
        
    } catch (FatalException e) {
        // Permanent failure - don't requeue, send to DLQ
        channel.basicNack(msg.getMessageProperties().getDeliveryTag(), false, false);
    }
}
```

#### Acknowledgment Methods

**basicAck(deliveryTag, multiple)**
- Acknowledge successful processing
- `multiple=false`: ACK single message
- `multiple=true`: ACK all messages up to deliveryTag

**basicNack(deliveryTag, multiple, requeue)**
- Negative acknowledgment
- `requeue=true`: Put back in queue for retry
- `requeue=false`: Send to DLQ

**basicReject(deliveryTag, requeue)**
- Reject single message
- Similar to NACK but only for one message

### When to Use Each?
- **ACK**: Successful processing
- **NACK with requeue**: Temporary errors (DB down, network issue)
- **NACK without requeue**: Permanent errors (invalid data, business rule violation)
- **REJECT**: Same as NACK but for single message

---

## 3. Retry Mechanism

### Spring AMQP Retry Configuration
```properties
spring.rabbitmq.listener.simple.retry.enabled=true
spring.rabbitmq.listener.simple.retry.initial-interval=3000
spring.rabbitmq.listener.simple.retry.max-attempts=3
spring.rabbitmq.listener.simple.retry.multiplier=2.0
```

### How It Works
1. **Attempt 1**: Immediate processing
2. **Attempt 2**: Wait 3 seconds (initial-interval)
3. **Attempt 3**: Wait 6 seconds (3 * 2.0 multiplier)
4. After 3 attempts: Send to DLQ (if configured) or drop

### Exponential Backoff Calculation
```
Wait Time = initial-interval * (multiplier ^ (attempt - 1))

Attempt 1: 0ms
Attempt 2: 3000ms
Attempt 3: 6000ms
Attempt 4: 12000ms (if max-attempts = 4)
```

### Custom Retry Configuration
```java
@Bean
public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
        ConnectionFactory connectionFactory) {
    SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
    factory.setConnectionFactory(connectionFactory);
    
    // Retry configuration
    RetryTemplate retryTemplate = new RetryTemplate();
    ExponentialBackOffPolicy backOffPolicy = new ExponentialBackOffPolicy();
    backOffPolicy.setInitialInterval(1000);
    backOffPolicy.setMultiplier(2.0);
    backOffPolicy.setMaxInterval(10000);
    retryTemplate.setBackOffPolicy(backOffPolicy);
    
    SimpleRetryPolicy retryPolicy = new SimpleRetryPolicy();
    retryPolicy.setMaxAttempts(3);
    retryTemplate.setRetryPolicy(retryPolicy);
    
    factory.setRetryTemplate(retryTemplate);
    
    return factory;
}
```

---

## 4. Publisher Confirms

### What Are Publisher Confirms?
Ensures messages successfully reach the broker.

### Configuration
```properties
spring.rabbitmq.publisher-confirm-type=correlated
spring.rabbitmq.publisher-returns=true
spring.rabbitmq.template.mandatory=true
```

### Confirm Types
1. **NONE**: No confirms (fastest, least reliable)
2. **SIMPLE**: Synchronous confirms (blocking)
3. **CORRELATED**: Asynchronous confirms (recommended)

### Implementation
```java
@Bean
public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
    RabbitTemplate template = new RabbitTemplate(connectionFactory);
    
    // Confirm callback - message reached broker
    template.setConfirmCallback((correlationData, ack, cause) -> {
        if (ack) {
            LOGGER.info("Message successfully sent to broker");
        } else {
            LOGGER.error("Message failed to reach broker: {}", cause);
            // Retry logic or alert
        }
    });
    
    // Return callback - message not routed to any queue
    template.setReturnsCallback(returned -> {
        LOGGER.warn("Message returned: {} - {} - {}",
            returned.getMessage(),
            returned.getReplyCode(),
            returned.getReplyText());
        // Handle unroutable messages
    });
    
    return template;
}
```

---

## 5. Message Persistence

### Durable Queues
```java
Queue queue = QueueBuilder.durable("myQueue").build();
// OR
Queue queue = new Queue("myQueue", true); // true = durable
```
- Survives broker restart
- All queues in this project are durable

### Non-Durable Queues
```java
Queue queue = new Queue("myQueue", false); // false = non-durable
```
- Deleted on broker restart
- Faster but risky
- Use only for temporary/cache data

### Persistent Messages
```java
rabbitTemplate.convertAndSend(exchange, routingKey, message, msg -> {
    msg.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
    return msg;
});
```

### Guarantees
- Durable Queue + Persistent Message = Survives broker restart
- Non-durable or non-persistent = Data loss on restart

---

## 6. Prefetch Count (QoS)

### What is Prefetch?
Number of unacknowledged messages a consumer can have at once.

### Configuration
```properties
spring.rabbitmq.listener.simple.prefetch=5
```

### How It Works
- Broker sends 5 messages to consumer
- As consumer ACKs, broker sends more
- Prevents overwhelming slow consumers
- Enables load balancing across multiple consumers

### Choosing the Right Value
- **Low (1-5)**: Fair distribution, better for long-processing tasks
- **High (10-50)**: Better throughput, use for fast processing
- **Very High (100+)**: Risk overwhelming consumer

### Impact on Performance
```
Prefetch = 1:  Consumer A: [###], Consumer B: [###] (Perfectly balanced)
Prefetch = 10: Consumer A: [##########], Consumer B: [####] (Faster consumer gets more)
```

---

## 7. Circuit Breaker Pattern

### Why?
Prevent cascading failures when downstream services fail.

### Implementation Approach
```java
private final CircuitBreaker circuitBreaker = CircuitBreaker.ofDefaults("rabbitmq");

public void sendMessage(String message) {
    Try<Void> result = Try.run(() -> 
        circuitBreaker.executeSupplier(() -> {
            rabbitTemplate.convertAndSend(exchange, routingKey, message);
            return null;
        })
    );
    
    if (result.isFailure()) {
        LOGGER.error("Circuit breaker open, message not sent: {}", message);
        // Store locally or use alternative delivery
    }
}
```

---

## 8. Idempotency

### Why?
Messages might be delivered more than once (network issues, retries).

### Strategies

#### 1. Idempotent Operations
Design operations that can be safely repeated:
```java
// Good: Set email to value (idempotent)
user.setEmail("new@email.com");

// Bad: Increment counter (not idempotent)
account.balance += amount;

// Good: Set balance to specific value
account.balance = calculatedBalance;
```

#### 2. Message Deduplication
```java
@Service
public class DeduplicationService {
    private final Set<String> processedMessageIds = new ConcurrentHashMap<>();
    
    public boolean isDuplicate(String messageId) {
        return !processedMessageIds.add(messageId);
    }
}

@RabbitListener(queues = "myQueue")
public void consume(Message message) {
    String messageId = message.getMessageProperties().getMessageId();
    
    if (deduplicationService.isDuplicate(messageId)) {
        LOGGER.warn("Duplicate message detected: {}", messageId);
        return; // Skip processing
    }
    
    processMessage(message);
}
```

#### 3. Database Constraints
Use unique constraints to prevent duplicate processing:
```sql
CREATE TABLE processed_messages (
    message_id VARCHAR(255) PRIMARY KEY,
    processed_at TIMESTAMP
);
```

---

## 9. Monitoring and Alerting

### Key Metrics to Monitor
1. **Queue Depth**: Messages waiting in queue
2. **Consumer Count**: Active consumers
3. **Message Rate**: Messages/second
4. **DLQ Size**: Failed messages
5. **Unacked Messages**: Messages being processed
6. **Connection Count**: Active connections

### Setting Up Alerts
```yaml
# Example alert conditions
alerts:
  - queue_depth > 10000: High backlog
  - dlq_size > 100: Many failures
  - consumer_count = 0: No consumers!
  - message_age > 300s: Messages stuck
```

### Health Checks
```java
@Component
public class RabbitMQHealthIndicator implements HealthIndicator {
    private final RabbitTemplate rabbitTemplate;
    
    @Override
    public Health health() {
        try {
            rabbitTemplate.execute(channel -> {
                channel.queueDeclarePassive("myQueue");
                return null;
            });
            return Health.up().build();
        } catch (Exception e) {
            return Health.down(e).build();
        }
    }
}
```

---

## 10. Error Handling Best Practices

### Checklist
- ✅ Use manual acknowledgment for critical operations
- ✅ Configure DLQ for all production queues
- ✅ Implement retry with exponential backoff
- ✅ Enable publisher confirms
- ✅ Use durable queues and persistent messages
- ✅ Set appropriate prefetch count
- ✅ Implement idempotency
- ✅ Monitor queue metrics
- ✅ Log all errors with context
- ✅ Have DLQ replay mechanism

### Error Handling Decision Tree
```
Message Received
  ↓
Can Process?
  ├─ YES → Process → ACK
  ├─ NO (Temporary) → NACK with requeue → Retry
  └─ NO (Permanent) → NACK without requeue → DLQ
       ↓
  Log for investigation
  Store in database
  Alert operations
```

### Common Pitfalls to Avoid
- ❌ Using auto-ACK for critical operations
- ❌ Infinite retry loops without DLQ
- ❌ No monitoring of DLQ
- ❌ Blocking operations in consumer
- ❌ No timeout on message processing
- ❌ Ignoring publisher confirms
- ❌ Not handling connection failures

