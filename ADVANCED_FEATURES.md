# Advanced RabbitMQ Features

## Overview
This document covers advanced RabbitMQ features and optimization techniques for production deployments.

---

## 1. Message TTL (Time To Live)

### Queue-Level TTL
All messages in the queue expire after specified time.

```java
@Bean
public Queue ttlQueue() {
    return QueueBuilder.durable("ttlQueue")
        .ttl(60000) // 60 seconds
        .build();
}
```

**Use Cases:**
- Session caches
- Temporary data storage
- Rate limiting windows
- Cleanup automation

### Per-Message TTL
Individual messages can have different TTL.

```java
rabbitTemplate.convertAndSend(exchange, routingKey, message, msg -> {
    msg.getMessageProperties().setExpiration("5000"); // 5 seconds
    return msg;
});
```

**Priority Order:**
1. Per-message TTL (if set)
2. Queue TTL (if per-message not set)
3. No expiration (if neither set)

### TTL with DLQ
Expired messages can be routed to DLQ:

```java
@Bean
public Queue queueWithTTLAndDLQ() {
    return QueueBuilder.durable("queueWithTTL")
        .ttl(10000) // 10 seconds
        .deadLetterExchange("dlqExchange")
        .deadLetterRoutingKey("expired")
        .build();
}
```

---

## 2. Priority Queues

### Configuration
```java
@Bean
public Queue priorityQueue() {
    return QueueBuilder.durable("priorityQueue")
        .maxPriority(10) // 0-10 priority levels
        .build();
}
```

### Sending Messages
```java
rabbitTemplate.convertAndSend(exchange, routingKey, message, msg -> {
    msg.getMessageProperties().setPriority(8); // High priority
    return msg;
});
```

### Important Notes
- Priority only matters when queue has backlog
- If consumer keeps up, priority has no effect
- Higher number = higher priority (10 is max)
- Queue must be empty when setting max-priority

### Use Cases
- Critical vs. normal operations
- VIP customer processing
- System alerts vs. regular messages
- Emergency workflows

---

## 3. Message Delays (Delayed Messages)

### Plugin-Based Delay (Recommended)
Install RabbitMQ Delayed Message Plugin:

```bash
rabbitmq-plugins enable rabbitmq_delayed_message_exchange
```

```java
@Bean
public CustomExchange delayedExchange() {
    Map<String, Object> args = new HashMap<>();
    args.put("x-delayed-type", "direct");
    return new CustomExchange("delayedExchange", "x-delayed-message", true, false, args);
}
```

Send delayed message:
```java
rabbitTemplate.convertAndSend(exchange, routingKey, message, msg -> {
    msg.getMessageProperties().setDelay(5000); // 5 second delay
    return msg;
});
```

### TTL-Based Delay (No Plugin)
Use TTL with DLQ for delays:

```java
// Delay queue (no consumers, messages expire)
@Bean
public Queue delayQueue() {
    return QueueBuilder.durable("delayQueue")
        .ttl(5000) // 5 second delay
        .deadLetterExchange("actualExchange")
        .deadLetterRoutingKey("process")
        .build();
}

// Actual processing queue
@Bean
public Queue processingQueue() {
    return new Queue("processingQueue", true);
}
```

### Use Cases
- Scheduled reminders
- Retry with delay
- Rate limiting
- Deferred job execution
- Appointment notifications

---

## 4. Lazy Queues

### What Are Lazy Queues?
Messages written to disk immediately, not kept in RAM.

### Configuration
```java
@Bean
public Queue lazyQueue() {
    return QueueBuilder.durable("lazyQueue")
        .lazy() // Enable lazy mode
        .build();
}
```

### When to Use?
- ✅ Very large queues (millions of messages)
- ✅ Large message sizes
- ✅ Predictable memory usage
- ❌ Need maximum throughput
- ❌ Small messages, fast processing

### Trade-offs
- **Pro**: Predictable memory usage
- **Pro**: Handle larger queues
- **Con**: Slower throughput
- **Con**: Higher disk I/O

---

## 5. Quorum Queues

### What Are Quorum Queues?
Replicated queues using Raft consensus. High availability and data safety.

### Configuration
```java
@Bean
public Queue quorumQueue() {
    return QueueBuilder.durable("quorumQueue")
        .quorum() // Enable quorum mode
        .build();
}
```

### Benefits
- Data replicated across cluster nodes
- Automatic leader election
- No message loss on node failure
- Poison message handling
- Built-in DLQ support

### When to Use?
- ✅ High availability required
- ✅ Data loss unacceptable
- ✅ Running RabbitMQ cluster
- ❌ Single node deployment
- ❌ Maximum performance needed

### Configuration Options
```java
@Bean
public Queue advancedQuorumQueue() {
    return QueueBuilder.durable("quorumQueue")
        .quorum()
        .deliveryLimit(3) // DLQ after 3 failed attempts
        .deadLetterExchange("dlqExchange")
        .deadLetterRoutingKey("failed")
        .build();
}
```

---

## 6. Stream Queues

### What Are Stream Queues?
Append-only log of messages. Messages persist and can be replayed.

### Configuration
```java
@Bean
public Queue streamQueue() {
    Map<String, Object> args = new HashMap<>();
    args.put("x-queue-type", "stream");
    args.put("x-max-length-bytes", 20_000_000_000L); // 20GB
    args.put("x-stream-max-segment-size-bytes", 500_000_000); // 500MB
    
    return new Queue("streamQueue", true, false, false, args);
}
```

### Consumer with Offset
```java
@RabbitListener(queues = "streamQueue")
public void consume(Message message) {
    long offset = (Long) message.getMessageProperties()
        .getHeader("x-stream-offset");
    
    // Process message
    // Messages not removed from stream
}
```

### Use Cases
- Event sourcing
- Audit logs
- Replay requirements
- Time-series data
- Analytics pipelines

### Benefits
- Non-destructive reads
- Multiple consumers with independent offsets
- Time-based retention
- High throughput

---

## 7. Alternate Exchange

### What Is It?
Handles unroutable messages instead of dropping them.

### Configuration
```java
@Bean
public TopicExchange mainExchange() {
    return ExchangeBuilder.topicExchange("mainExchange")
        .durable(true)
        .alternate("alternateExchange") // Unrouted messages go here
        .build();
}

@Bean
public FanoutExchange alternateExchange() {
    return new FanoutExchange("alternateExchange");
}

@Bean
public Queue unroutedQueue() {
    return new Queue("unroutedQueue", true);
}

@Bean
public Binding alternateBinding() {
    return BindingBuilder.bind(unroutedQueue())
        .to(alternateExchange());
}
```

### Use Cases
- Debugging routing issues
- Logging unrouted messages
- Fallback routing
- Monitoring message flow

---

## 8. Message Grouping (Consumer Groups)

### Implementation
```java
// Messages with same grouping key processed by same consumer
rabbitTemplate.convertAndSend(exchange, routingKey, message, msg -> {
    msg.getMessageProperties().setHeader("x-group", userId);
    return msg;
});
```

### Use Cases
- User-specific processing
- Session affinity
- Ordered processing per user
- Stateful operations

---

## 9. Consistent Hash Exchange

### Configuration
```java
@Bean
public CustomExchange consistentHashExchange() {
    Map<String, Object> args = new HashMap<>();
    return new CustomExchange("consistentHashExchange", "x-consistent-hash", true, false, args);
}

@Bean
public Binding hashBinding1() {
    return BindingBuilder.bind(queue1())
        .to(consistentHashExchange())
        .with("1") // Weight
        .noargs();
}
```

### Use Cases
- Load balancing with affinity
- Sharding
- Distributed processing
- Cache distribution

---

## 10. Federation and Shovel

### Federation
Connect RabbitMQ brokers across data centers.

```bash
# Enable federation plugin
rabbitmq-plugins enable rabbitmq_federation

# Configure upstream
rabbitmqctl set_parameter federation-upstream dc2 \
  '{"uri":"amqp://guest:guest@dc2-broker:5672"}'
```

### Shovel
Move messages between queues/brokers.

```bash
# Enable shovel plugin
rabbitmq-plugins enable rabbitmq_shovel

# Configure shovel
rabbitmqctl set_parameter shovel my-shovel \
  '{"src-uri":"amqp://","src-queue":"source",
    "dest-uri":"amqp://other-broker","dest-queue":"dest"}'
```

### Use Cases
- Multi-datacenter setup
- Message migration
- Cross-region replication
- Disaster recovery

---

## 11. Message Compression

### Implementation
```java
@Bean
public RabbitTemplate rabbitTemplate(ConnectionFactory connectionFactory) {
    RabbitTemplate template = new RabbitTemplate(connectionFactory);
    
    template.setBeforePublishPostProcessors(message -> {
        byte[] body = message.getBody();
        
        if (body.length > 1024) { // Compress if > 1KB
            byte[] compressed = compress(body);
            message.getMessageProperties().setHeader("compressed", true);
            return new Message(compressed, message.getMessageProperties());
        }
        
        return message;
    });
    
    return template;
}

private byte[] compress(byte[] data) {
    // Use Gzip, LZ4, or Snappy
    try (ByteArrayOutputStream baos = new ByteArrayOutputStream();
         GZIPOutputStream gzos = new GZIPOutputStream(baos)) {
        gzos.write(data);
        gzos.finish();
        return baos.toByteArray();
    } catch (IOException e) {
        throw new RuntimeException(e);
    }
}
```

---

## 12. Batching

### Producer Batching
```java
public void sendBatch(List<Order> orders) {
    rabbitTemplate.execute(channel -> {
        for (Order order : orders) {
            byte[] body = objectMapper.writeValueAsBytes(order);
            channel.basicPublish(exchange, routingKey, null, body);
        }
        channel.waitForConfirmsOrDie(5000);
        return null;
    });
}
```

### Consumer Batching
```java
@RabbitListener(queues = "batchQueue", containerFactory = "batchContainerFactory")
public void consumeBatch(List<Order> orders) {
    // Process batch of messages
    orderService.processBatch(orders);
}

@Bean
public SimpleRabbitListenerContainerFactory batchContainerFactory(
        ConnectionFactory connectionFactory) {
    SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
    factory.setConnectionFactory(connectionFactory);
    factory.setBatchListener(true);
    factory.setBatchSize(10); // Process 10 messages at once
    factory.setConsumerBatchEnabled(true);
    return factory;
}
```

---

## 13. Performance Optimization

### Connection Pooling
```properties
spring.rabbitmq.cache.connection.mode=CONNECTION
spring.rabbitmq.cache.connection.size=10
spring.rabbitmq.cache.channel.size=100
spring.rabbitmq.cache.channel.checkout-timeout=5000
```

### Publisher Confirms Optimization
```java
// Use async confirms for better performance
rabbitTemplate.setConfirmCallback((correlationData, ack, cause) -> {
    if (ack) {
        // Handle success asynchronously
    } else {
        // Handle failure asynchronously
    }
});
```

### Prefetch Tuning
```properties
# Balance between throughput and fair distribution
spring.rabbitmq.listener.simple.prefetch=10

# For long-running tasks
spring.rabbitmq.listener.simple.prefetch=1

# For fast processing
spring.rabbitmq.listener.simple.prefetch=50
```

### Thread Pool Optimization
```java
@Bean
public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
        ConnectionFactory connectionFactory) {
    SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
    factory.setConnectionFactory(connectionFactory);
    factory.setConcurrentConsumers(5); // Min consumers
    factory.setMaxConcurrentConsumers(10); // Max consumers
    factory.setPrefetchCount(10);
    return factory;
}
```

---

## 14. Security Features

### SSL/TLS
```properties
spring.rabbitmq.ssl.enabled=true
spring.rabbitmq.ssl.key-store=classpath:keystore.p12
spring.rabbitmq.ssl.key-store-password=secret
spring.rabbitmq.ssl.trust-store=classpath:truststore.jks
spring.rabbitmq.ssl.trust-store-password=secret
```

### Message Encryption
```java
public void sendEncrypted(String message) {
    byte[] encrypted = encryptionService.encrypt(message.getBytes());
    
    rabbitTemplate.convertAndSend(exchange, routingKey, encrypted, msg -> {
        msg.getMessageProperties().setHeader("encrypted", true);
        msg.getMessageProperties().setHeader("algorithm", "AES-256");
        return msg;
    });
}

@RabbitListener(queues = "secureQueue")
public void consumeEncrypted(byte[] encrypted, Message message) {
    boolean isEncrypted = message.getMessageProperties()
        .getHeader("encrypted");
    
    if (isEncrypted) {
        byte[] decrypted = encryptionService.decrypt(encrypted);
        processMessage(new String(decrypted));
    }
}
```

---

## 15. Monitoring and Management

### Management API
```java
@Service
public class RabbitMQMonitor {
    private final RestTemplate restTemplate;
    
    public QueueInfo getQueueInfo(String queueName) {
        String url = "http://localhost:15672/api/queues/%2f/" + queueName;
        
        HttpHeaders headers = new HttpHeaders();
        headers.setBasicAuth("guest", "guest");
        
        ResponseEntity<QueueInfo> response = restTemplate.exchange(
            url,
            HttpMethod.GET,
            new HttpEntity<>(headers),
            QueueInfo.class
        );
        
        return response.getBody();
    }
}
```

### Metrics Integration
```java
@Configuration
public class MetricsConfig {
    @Bean
    public MicrometerRabbitListenerObservationConvention customConvention() {
        return new DefaultRabbitListenerObservationConvention() {
            @Override
            public KeyValues getLowCardinalityKeyValues(RabbitListenerObservationContext context) {
                return KeyValues.of(
                    "queue", context.getListenerQueue(),
                    "consumer", context.getListenerMethod().getName()
                );
            }
        };
    }
}
```

---

## Performance Benchmarks

### Message Size Impact
| Message Size | Throughput (msg/s) | Latency (ms) |
|--------------|-------------------|--------------|
| 1 KB         | 50,000            | 2            |
| 10 KB        | 20,000            | 5            |
| 100 KB       | 5,000             | 15           |
| 1 MB         | 500               | 150          |

### Exchange Type Performance
| Exchange Type | Throughput | Latency |
|---------------|-----------|---------|
| Fanout        | Highest   | Lowest  |
| Direct        | High      | Low     |
| Topic         | Medium    | Medium  |
| Headers       | Low       | High    |

### Queue Type Comparison
| Feature       | Classic | Quorum | Stream |
|---------------|---------|--------|--------|
| Throughput    | High    | Medium | Highest |
| Durability    | Medium  | High   | Highest |
| Replication   | No      | Yes    | Yes    |
| Replay        | No      | No     | Yes    |
| Memory Usage  | High    | Medium | Low    |

