# RabbitMQ in Microservices - Patterns and Best Practices

## Overview
This document covers common messaging patterns and best practices when using RabbitMQ in microservices architecture.

---

## 1. Common Microservices Patterns

### 1.1 Event-Driven Architecture

#### Pattern Description
Services publish events when state changes occur. Other services subscribe to events they're interested in.

#### Implementation in This Project
```java
// Order Service publishes event
@PostMapping("/create-order")
public ResponseEntity<Order> createOrder(@RequestBody Order order) {
    Order saved = orderRepository.save(order);
    
    // Publish order created event
    Notification notification = new Notification(
        UUID.randomUUID().toString(),
        order.getCustomerId(),
        "Order created: " + order.getOrderId(),
        "ORDER_CREATED",
        System.currentTimeMillis()
    );
    
    fanoutExchangeProducer.broadcastNotification(notification);
    return ResponseEntity.ok(saved);
}

// Multiple services consume the event
// - Email Service sends confirmation
// - SMS Service sends notification  
// - Inventory Service reserves items
// - Analytics Service tracks metrics
```

#### When to Use?
- ✅ Multiple services need to react to same event
- ✅ Services are loosely coupled
- ✅ Eventual consistency is acceptable
- ❌ Need immediate consistency
- ❌ Complex transactions required

---

### 1.2 Command Pattern (Direct Exchange)

#### Pattern Description
One service sends a command to another specific service. Point-to-point communication.

#### Implementation
```java
// API Gateway sends command to Order Service
directExchangeProducer.sendOrder(new Order(...));

// Only Order Service processes it
@RabbitListener(queues = {"orderQueue"})
public void handleOrder(Order order) {
    processOrder(order);
}
```

#### When to Use?
- ✅ Specific service must handle the request
- ✅ Direct service-to-service communication
- ✅ Task delegation
- ❌ Multiple services need same message
- ❌ Broadcasting required

---

### 1.3 Work Queue Pattern (Competing Consumers)

#### Pattern Description
Multiple consumers compete for tasks from a queue. Load balancing and parallel processing.

#### Implementation
```java
// Producer sends tasks
for (int i = 0; i < 100; i++) {
    producer.sendMessage("Task " + i);
}

// Multiple consumer instances (scale horizontally)
// Instance 1: Processes Task 1, 3, 5, 7...
// Instance 2: Processes Task 2, 4, 6, 8...
// Instance 3: Processes Task 9, 11, 13...
```

#### Configuration
```properties
# Fair dispatch - each consumer gets messages as they ACK
spring.rabbitmq.listener.simple.prefetch=1
```

#### When to Use?
- ✅ Long-running tasks
- ✅ Need horizontal scaling
- ✅ Load balancing required
- ✅ Background job processing
- ❌ Order must be preserved
- ❌ Single consumer must process all

---

### 1.4 Request-Reply Pattern (RPC)

#### Pattern Description
Synchronous-like communication over RabbitMQ. Client sends request, waits for reply.

#### Implementation
```java
// Client sends request and waits for reply
public String calculateTax(Order order) {
    String correlationId = UUID.randomUUID().toString();
    
    Message message = messageConverter.toMessage(order, new MessageProperties());
    message.getMessageProperties().setReplyTo("replyQueue");
    message.getMessageProperties().setCorrelationId(correlationId);
    
    rabbitTemplate.send("rpcExchange", "rpc", message);
    
    // Wait for reply (with timeout)
    Message reply = rabbitTemplate.receive("replyQueue", 5000);
    
    if (reply != null && correlationId.equals(reply.getMessageProperties().getCorrelationId())) {
        return new String(reply.getBody());
    }
    
    throw new TimeoutException("No reply received");
}

// Server processes and replies
@RabbitListener(queues = "rpcQueue")
public void handleRPCRequest(Order order, Message message, Channel channel) {
    String reply = taxCalculator.calculate(order);
    
    MessageProperties props = new MessageProperties();
    props.setCorrelationId(message.getMessageProperties().getCorrelationId());
    
    Message replyMessage = new Message(reply.getBytes(), props);
    
    rabbitTemplate.send(
        "", // default exchange
        message.getMessageProperties().getReplyTo(),
        replyMessage
    );
}
```

#### When to Use?
- ✅ Need response from another service
- ✅ Synchronous behavior required
- ✅ Timeout handling needed
- ❌ Simple HTTP call would suffice
- ❌ Fire-and-forget messaging

---

### 1.5 Saga Pattern (Distributed Transactions)

#### Pattern Description
Manages distributed transactions across microservices using compensating actions.

#### Implementation - Choreography Based
```java
// Order Service - Step 1
public void createOrder(Order order) {
    orderRepository.save(order);
    rabbitTemplate.convertAndSend("saga.order.created", order);
}

// Payment Service - Step 2
@RabbitListener(queues = "paymentQueue")
public void processPayment(Order order) {
    try {
        paymentService.charge(order);
        rabbitTemplate.convertAndSend("saga.payment.completed", order);
    } catch (PaymentException e) {
        rabbitTemplate.convertAndSend("saga.payment.failed", order);
    }
}

// Inventory Service - Step 3
@RabbitListener(queues = "inventoryQueue")
public void reserveInventory(Order order) {
    try {
        inventoryService.reserve(order);
        rabbitTemplate.convertAndSend("saga.inventory.reserved", order);
    } catch (Exception e) {
        rabbitTemplate.convertAndSend("saga.inventory.failed", order);
    }
}

// Order Service - Compensation (if failure occurs)
@RabbitListener(queues = "compensationQueue")
public void compensate(Order order) {
    // Rollback actions
    orderRepository.updateStatus(order.getId(), "CANCELLED");
    rabbitTemplate.convertAndSend("saga.refund.initiated", order);
}
```

#### When to Use?
- ✅ Distributed transactions across services
- ✅ Eventual consistency acceptable
- ✅ Need compensating actions
- ❌ Need ACID transactions
- ❌ Simple single-service operations

---

## 2. Message Routing Strategies

### 2.1 Topic-Based Routing
```java
// Publisher
rabbitTemplate.convertAndSend("events", "order.created.us", order);
rabbitTemplate.convertAndSend("events", "order.created.eu", order);

// Consumers
@RabbitListener(queues = "usOrderQueue", bindings = @QueueBinding(
    value = @Queue("usOrderQueue"),
    exchange = @Exchange("events"),
    key = "order.created.us"
))
public void handleUSOrders(Order order) { }

@RabbitListener(queues = "allOrderQueue", bindings = @QueueBinding(
    value = @Queue("allOrderQueue"),
    exchange = @Exchange("events"),
    key = "order.created.*"
))
public void handleAllOrders(Order order) { }
```

### 2.2 Content-Based Routing (Headers)
```java
// Route based on message properties
MessageProperties props = new MessageProperties();
props.setHeader("region", "US");
props.setHeader("priority", "HIGH");
props.setHeader("type", "ORDER");

Message message = messageConverter.toMessage(order, props);
rabbitTemplate.send("headersExchange", "", message);
```

### 2.3 Multi-Tenant Routing
```java
// Tenant-specific queues
String queueName = "orders." + tenantId;
String routingKey = "order." + tenantId;

rabbitTemplate.convertAndSend("multiTenantExchange", routingKey, order);
```

---

## 3. Scalability Patterns

### 3.1 Horizontal Scaling
```yaml
# Docker Compose - Multiple consumer instances
services:
  order-consumer-1:
    image: order-service
    environment:
      - INSTANCE_ID=1
      
  order-consumer-2:
    image: order-service
    environment:
      - INSTANCE_ID=2
      
  order-consumer-3:
    image: order-service
    environment:
      - INSTANCE_ID=3
```

**Result**: Messages automatically distributed across instances (round-robin with prefetch).

### 3.2 Priority-Based Processing
```java
// Critical orders get priority
public void createOrder(Order order) {
    int priority = order.isUrgent() ? 10 : 5;
    
    rabbitTemplate.convertAndSend(
        "priorityExchange",
        "priority",
        order,
        msg -> {
            msg.getMessageProperties().setPriority(priority);
            return msg;
        }
    );
}
```

### 3.3 Rate Limiting
```java
@Configuration
public class RateLimitConfig {
    @Bean
    public Queue rateLimitedQueue() {
        return QueueBuilder.durable("rateLimitedQueue")
            .maxLength(1000) // Max queue size
            .overflow(QueueBuilder.Overflow.rejectPublish) // Reject if full
            .build();
    }
}
```

---

## 4. Resilience Patterns

### 4.1 Circuit Breaker
```java
@Service
public class ResilientProducer {
    private final CircuitBreaker circuitBreaker;
    private final RabbitTemplate rabbitTemplate;
    
    public void sendWithCircuitBreaker(String message) {
        Try<Void> result = Try.run(() -> 
            circuitBreaker.executeSupplier(() -> {
                rabbitTemplate.convertAndSend("exchange", "key", message);
                return null;
            })
        );
        
        if (result.isFailure()) {
            // Fallback: Store locally or alternative delivery
            fallbackStorage.save(message);
        }
    }
}
```

### 4.2 Bulkhead Pattern
```java
@Configuration
public class BulkheadConfig {
    @Bean("criticalExecutor")
    public ThreadPoolTaskExecutor criticalExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(10);
        executor.setMaxPoolSize(20);
        executor.setQueueCapacity(100);
        return executor;
    }
    
    @Bean("normalExecutor")
    public ThreadPoolTaskExecutor normalExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(5);
        executor.setMaxPoolSize(10);
        executor.setQueueCapacity(50);
        return executor;
    }
}

// Separate thread pools for different priorities
@RabbitListener(queues = "criticalQueue", executor = "criticalExecutor")
public void handleCritical(Order order) { }

@RabbitListener(queues = "normalQueue", executor = "normalExecutor")
public void handleNormal(Order order) { }
```

### 4.3 Timeout Pattern
```java
@RabbitListener(queues = "longRunningQueue")
public void processWithTimeout(Order order) {
    ExecutorService executor = Executors.newSingleThreadExecutor();
    
    Future<Void> future = executor.submit(() -> {
        processOrder(order);
        return null;
    });
    
    try {
        future.get(30, TimeUnit.SECONDS); // 30 second timeout
    } catch (TimeoutException e) {
        future.cancel(true);
        LOGGER.error("Processing timeout for order: {}", order.getOrderId());
        // Send to DLQ or retry queue
    }
}
```

---

## 5. Data Consistency Patterns

### 5.1 Outbox Pattern
```java
// Ensures message sent only if DB transaction succeeds
@Transactional
public void createOrder(Order order) {
    // Save to database
    orderRepository.save(order);
    
    // Save message to outbox table
    OutboxMessage outbox = new OutboxMessage(
        UUID.randomUUID().toString(),
        "order.created",
        objectMapper.writeValueAsString(order),
        LocalDateTime.now()
    );
    outboxRepository.save(outbox);
    
    // Separate process sends messages from outbox
}

@Scheduled(fixedDelay = 1000)
public void processOutbox() {
    List<OutboxMessage> messages = outboxRepository.findUnprocessed();
    
    for (OutboxMessage msg : messages) {
        rabbitTemplate.convertAndSend(msg.getExchange(), msg.getRoutingKey(), msg.getPayload());
        outboxRepository.markProcessed(msg.getId());
    }
}
```

### 5.2 Event Sourcing
```java
// Store events instead of current state
public void createOrder(Order order) {
    OrderCreatedEvent event = new OrderCreatedEvent(order);
    eventStore.save(event);
    
    // Publish event to RabbitMQ
    rabbitTemplate.convertAndSend("events", "order.created", event);
}

// Rebuild state from events
public Order getOrder(String orderId) {
    List<OrderEvent> events = eventStore.findByOrderId(orderId);
    
    Order order = new Order();
    for (OrderEvent event : events) {
        order.apply(event);
    }
    
    return order;
}
```

---

## 6. Monitoring and Observability

### 6.1 Distributed Tracing
```java
@Component
public class TracingAspect {
    @Around("@annotation(org.springframework.amqp.rabbit.annotation.RabbitListener)")
    public Object traceRabbitListener(ProceedingJoinPoint pjp) throws Throwable {
        Span span = tracer.nextSpan().name("rabbitmq.consumer").start();
        
        try (Tracer.SpanInScope ws = tracer.withSpanInScope(span)) {
            return pjp.proceed();
        } finally {
            span.finish();
        }
    }
}
```

### 6.2 Metrics Collection
```java
@Service
public class MessageMetrics {
    private final MeterRegistry meterRegistry;
    
    public void recordMessageSent(String exchange, String routingKey) {
        meterRegistry.counter(
            "rabbitmq.messages.sent",
            "exchange", exchange,
            "routing_key", routingKey
        ).increment();
    }
    
    public void recordMessageProcessed(String queue, boolean success) {
        meterRegistry.counter(
            "rabbitmq.messages.processed",
            "queue", queue,
            "success", String.valueOf(success)
        ).increment();
    }
}
```

---

## 7. Best Practices for Microservices

### Architecture
- ✅ Use events for loose coupling
- ✅ Use commands for tight coupling
- ✅ Implement idempotency
- ✅ Design for eventual consistency
- ✅ Use DLQ for error handling
- ✅ Implement circuit breakers
- ✅ Monitor queue metrics

### Message Design
- ✅ Include message ID for deduplication
- ✅ Include correlation ID for tracing
- ✅ Include timestamp
- ✅ Version your message schemas
- ✅ Keep messages small (< 100KB)
- ✅ Use compression for large payloads

### Reliability
- ✅ Use durable queues and persistent messages
- ✅ Enable publisher confirms
- ✅ Use manual acknowledgment
- ✅ Implement retry with backoff
- ✅ Set appropriate TTL
- ✅ Configure prefetch count

### Performance
- ✅ Use appropriate exchange type
- ✅ Scale consumers horizontally
- ✅ Optimize prefetch count
- ✅ Use priority queues for critical messages
- ✅ Monitor and tune thread pools
- ✅ Use batch processing when applicable

### Security
- ✅ Use TLS for connections
- ✅ Implement authentication and authorization
- ✅ Encrypt sensitive message content
- ✅ Use virtual hosts for isolation
- ✅ Implement rate limiting
- ✅ Audit message flows

---

## 8. Anti-Patterns to Avoid

### ❌ Synchronous RPC Over Async Messaging
Instead of mimicking HTTP calls, embrace async patterns.

### ❌ Large Messages
Don't send files through RabbitMQ. Send references/URLs instead.

### ❌ No Error Handling
Always implement DLQ and retry logic.

### ❌ Tight Coupling
Don't create dependencies between services through messages.

### ❌ No Monitoring
Always monitor queue depths, rates, and errors.

### ❌ Ignoring Idempotency
Always design for message redelivery.

### ❌ Blocking Operations in Consumers
Never block consumer threads with long-running or I/O operations.

---

## 9. Migration Strategy

### From Monolith to Microservices
1. **Identify Bounded Contexts**: Define service boundaries
2. **Start with Events**: Implement event publishing in monolith
3. **Extract Services**: Move functionality to microservices
4. **Use Strangler Pattern**: Gradually replace monolith
5. **Monitor Everything**: Track metrics during migration

### From HTTP to Messaging
1. **Add Async Endpoints**: Parallel to existing HTTP
2. **Dual Writing**: Write to both HTTP and message queue
3. **Switch Consumers**: Move consumers to message queue
4. **Remove HTTP**: Deprecate old endpoints
5. **Optimize**: Tune performance and reliability

