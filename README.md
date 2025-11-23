# RabbitMQ Comprehensive Learning Project

## Overview
This project demonstrates all essential RabbitMQ concepts needed for microservices architecture using Spring Boot 3.4.12 and RabbitMQ 4.2.1-management.

## Project Structure
```
src/main/java/com/learn/rabbitmq/
├── config/
│   └── RabbitMQConfig.java          # All queue, exchange, and binding configurations
├── consumer/
│   ├── RabbitMQConsumer.java        # Basic string consumer
│   ├── RabbitMQJsonConsumer.java    # JSON consumer
│   ├── DirectExchangeConsumer.java   # Direct exchange consumers
│   ├── FanoutExchangeConsumer.java   # Fanout exchange consumers
│   ├── HeadersExchangeConsumer.java  # Headers exchange consumers
│   ├── PriorityQueueConsumer.java    # Priority queue consumer
│   ├── TTLMessageConsumer.java       # TTL message consumer
│   ├── DelayedMessageConsumer.java   # Delayed message consumer
│   ├── ManualAckConsumer.java        # Manual acknowledgment consumer
│   └── DeadLetterQueueConsumer.java  # DLQ consumer
├── producer/
│   ├── RabbitMQProducer.java         # Basic string producer
│   ├── RabbitMQJsonProducer.java     # JSON producer
│   ├── DirectExchangeProducer.java   # Direct exchange producer
│   ├── FanoutExchangeProducer.java   # Fanout exchange producer
│   ├── HeadersExchangeProducer.java  # Headers exchange producer
│   ├── PriorityQueueProducer.java    # Priority queue producer
│   ├── TTLMessageProducer.java       # TTL message producer
│   ├── DelayedMessageProducer.java   # Delayed message producer
│   └── DLQProducer.java              # DLQ test producer
├── controller/
│   ├── MessageController.java            # Basic message endpoints
│   ├── MessageJsonController.java        # JSON message endpoints
│   ├── DirectExchangeController.java     # Direct exchange endpoints
│   ├── FanoutExchangeController.java     # Fanout exchange endpoints
│   ├── HeadersExchangeController.java    # Headers exchange endpoints
│   ├── PriorityQueueController.java      # Priority queue endpoints
│   ├── TTLMessageController.java         # TTL message endpoints
│   ├── DelayedMessageController.java     # Delayed message endpoints
│   └── DLQController.java                # DLQ test endpoints
└── dto/
    ├── User.java           # User data model
    ├── Order.java          # Order data model
    ├── Payment.java        # Payment data model
    ├── Notification.java   # Notification data model
    └── Document.java       # Document data model
```

## Concepts Covered

### 1. **Topic Exchange** ✅
- Pattern-based routing using routing keys with wildcards
- Flexible message routing based on patterns

### 2. **Direct Exchange** ✅
- Exact routing key matching
- Point-to-point messaging
- Used for Order and Payment processing

### 3. **Fanout Exchange** ✅
- Broadcasts messages to all bound queues
- No routing key consideration
- Perfect for notification systems (Email, SMS, Push)

### 4. **Headers Exchange** ✅
- Routes based on message header attributes
- More flexible than routing keys
- Used for document processing based on format and type

### 5. **Dead Letter Queue (DLQ)** ✅
- Handles failed messages
- Captures messages that exceed TTL
- Essential for error handling and debugging

### 6. **Message TTL (Time To Live)** ✅
- Queue-level TTL configuration
- Per-message TTL
- Automatic message expiration

### 7. **Priority Queues** ✅
- Message prioritization (0-10)
- High-priority messages processed first
- Essential for critical operations

### 8. **Delayed Messages** ✅
- Schedule message delivery
- Useful for reminder systems
- Delayed job processing

### 9. **Manual Acknowledgment** ✅
- Fine-grained control over message processing
- Supports ACK, NACK, and REJECT
- Essential for reliability

### 10. **Message Persistence** ✅
- Durable queues and exchanges
- Messages survive broker restarts

### 11. **Publisher Confirms** ✅
- Ensures message delivery to broker
- Configured via application.properties

### 12. **Prefetch Count** ✅
- Consumer optimization
- Load balancing across consumers
- Configured as 5 messages per consumer

### 13. **Retry Mechanism** ✅
- Automatic retry with exponential backoff
- 3 attempts with 2.0 multiplier
- Initial interval: 3 seconds

### 14. **JSON Message Conversion** ✅
- Automatic serialization/deserialization
- Type-safe message handling

## Quick Start

### Prerequisites
- Java 21
- Maven
- Docker Desktop with RabbitMQ container running:
  ```bash
  docker run -d --name rabbitmq -p 5672:5672 -p 15672:15672 rabbitmq:4.2.1-management
  ```

### Running the Application
```bash
mvnw spring-boot:run
```

### Accessing RabbitMQ Management UI
- URL: http://localhost:15672
- Username: guest
- Password: guest

## Testing the Features

See `API_EXAMPLES.md` for detailed API testing examples.

## Configuration

All RabbitMQ configurations are in:
- `src/main/resources/application.properties` - Properties
- `src/main/java/com/learn/rabbitmq/config/RabbitMQConfig.java` - Bean definitions

## Best Practices Implemented

1. ✅ **Durable Queues**: All queues survive broker restarts
2. ✅ **Publisher Confirms**: Ensures reliable message delivery
3. ✅ **Manual Acknowledgment**: Fine-grained control over message processing
4. ✅ **Dead Letter Queues**: Proper error handling
5. ✅ **Prefetch Count**: Optimized consumer performance
6. ✅ **Retry Mechanism**: Automatic retry with exponential backoff
7. ✅ **Clean Code**: Separation of concerns, single responsibility
8. ✅ **Type Safety**: Using DTOs for complex messages

## Learning Path

1. Start with basic Topic Exchange (already implemented)
2. Understand Direct Exchange for point-to-point messaging
3. Learn Fanout Exchange for broadcasting
4. Master Headers Exchange for complex routing
5. Implement error handling with DLQ
6. Add message prioritization
7. Work with TTL and delayed messages
8. Master manual acknowledgments for reliability

## Additional Resources

- `EXCHANGE_TYPES.md` - Detailed explanation of exchange types
- `ERROR_HANDLING.md` - Error handling strategies
- `ADVANCED_FEATURES.md` - Advanced RabbitMQ features
- `MICROSERVICES_PATTERNS.md` - Common microservices messaging patterns

## Notes

This project is designed as a comprehensive learning resource. Each feature is isolated and can be tested independently. The code follows clean code principles with proper separation of concerns.

