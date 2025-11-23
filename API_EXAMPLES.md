# API Testing Examples

This document provides comprehensive examples for testing all RabbitMQ features implemented in this project.

## Prerequisites
- RabbitMQ container running on localhost:5672
- Application running on localhost:8080
- Use curl, Postman, or any HTTP client

---

## 1. Basic Topic Exchange

### Send Simple Text Message
```bash
curl -X GET "http://localhost:8080/api/v1/publish?message=Hello%20RabbitMQ"
```

**Expected Flow:**
1. Message sent to `myExchange` with routing key `myRoutingKey`
2. Routed to `myQueue`
3. Consumed by `RabbitMQConsumer`
4. Check logs for: "Message received -> Hello RabbitMQ"

---

## 2. JSON Messages

### Send JSON User Object
```bash
curl -X POST http://localhost:8080/api/v1/publish/json \
  -H "Content-Type: application/json" \
  -d '{
    "id": 1,
    "name": "John Doe",
    "nationality": "USA"
  }'
```

**Expected Flow:**
1. User object sent to `myExchange` with routing key `myJsonRoutingKey`
2. Routed to `myJsonQueue`
3. Consumed by `RabbitMQJsonConsumer`
4. Check logs for User object details

---

## 3. Direct Exchange (Point-to-Point)

### Send Order
```bash
curl -X POST http://localhost:8080/api/v1/direct/order \
  -H "Content-Type: application/json" \
  -d '{
    "orderId": "ORD-001",
    "customerId": "CUST-123",
    "amount": 299.99,
    "status": "PENDING"
  }'
```

**Expected Flow:**
1. Order sent to `directExchange` with routing key `order`
2. Routed ONLY to `orderQueue`
3. Consumed by `DirectExchangeConsumer.consumeOrder()`
4. Payment queue does NOT receive this message

### Send Payment
```bash
curl -X POST http://localhost:8080/api/v1/direct/payment \
  -H "Content-Type: application/json" \
  -d '{
    "paymentId": "PAY-001",
    "orderId": "ORD-001",
    "amount": 299.99,
    "paymentMethod": "CREDIT_CARD"
  }'
```

**Expected Flow:**
1. Payment sent to `directExchange` with routing key `payment`
2. Routed ONLY to `paymentQueue`
3. Order queue does NOT receive this message

---

## 4. Fanout Exchange (Broadcasting)

### Broadcast Notification
```bash
curl -X POST http://localhost:8080/api/v1/fanout/broadcast \
  -H "Content-Type: application/json" \
  -d '{
    "notificationId": "NOTIF-001",
    "userId": "USER-123",
    "message": "Your order has been shipped!",
    "type": "ORDER_UPDATE",
    "timestamp": 1700000000000
  }'
```

**Expected Flow:**
1. Notification sent to `fanoutExchange` (no routing key needed)
2. Broadcasted to ALL three queues:
   - `emailQueue` → Email sent
   - `smsQueue` → SMS sent
   - `notificationQueue` → Push notification sent
3. Check logs for all three consumer methods firing

---

## 5. Headers Exchange (Metadata-based Routing)

### Send PDF Document
```bash
curl -X POST http://localhost:8080/api/v1/headers/document \
  -H "Content-Type: application/json" \
  -d '{
    "documentId": "DOC-001",
    "filename": "invoice.pdf",
    "format": "pdf",
    "type": "document",
    "content": null
  }'
```

**Expected Flow:**
1. Document sent to `headersExchange` with headers: `format=pdf, type=document`
2. Routed to `pdfQueue` (matches all headers)
3. NOT routed to `imageQueue`

### Send Image Document
```bash
curl -X POST http://localhost:8080/api/v1/headers/document \
  -H "Content-Type: application/json" \
  -d '{
    "documentId": "DOC-002",
    "filename": "photo.jpg",
    "format": "image",
    "type": "media",
    "content": null
  }'
```

**Expected Flow:**
1. Document sent with header: `format=image`
2. Routed to `imageQueue` (matches format header)
3. NOT routed to `pdfQueue` (type doesn't match)

---

## 6. Priority Queue

### Send Messages with Different Priorities
```bash
# Low priority
curl -X GET "http://localhost:8080/api/v1/priority/send?message=Low%20priority%20task&priority=1"

# Medium priority
curl -X GET "http://localhost:8080/api/v1/priority/send?message=Medium%20priority%20task&priority=5"

# High priority
curl -X GET "http://localhost:8080/api/v1/priority/send?message=High%20priority%20task&priority=10"

# Send them in reverse order
curl -X GET "http://localhost:8080/api/v1/priority/send?message=Task%203&priority=1"
curl -X GET "http://localhost:8080/api/v1/priority/send?message=Task%202&priority=5"
curl -X GET "http://localhost:8080/api/v1/priority/send?message=Task%201&priority=10"
```

**Expected Flow:**
1. Messages queued with priorities 0-10 (10 = highest)
2. Consumer processes HIGH priority messages first
3. Check logs to see Task 1 (priority 10) processed before Task 3 (priority 1)

---

## 7. TTL (Time To Live)

### Send Message with Queue Default TTL (60 seconds)
```bash
curl -X GET "http://localhost:8080/api/v1/ttl/send?message=This%20message%20expires%20in%2060s"
```

### Send Message with Custom TTL (10 seconds)
```bash
curl -X GET "http://localhost:8080/api/v1/ttl/send?message=This%20message%20expires%20in%2010s&ttl=10000"
```

**Expected Flow:**
1. Message sent to `ttlQueue`
2. If consumed before TTL, appears in consumer logs
3. If NOT consumed before TTL, message automatically deleted
4. Check RabbitMQ Management UI to see message count decrease after TTL

**Testing:**
1. Stop the application (so consumer doesn't consume)
2. Send messages with short TTL (5 seconds)
3. Wait 6 seconds
4. Check RabbitMQ Management UI - messages should be gone

---

## 8. Delayed Messages

### Send Message with 5 Second Delay
```bash
curl -X GET "http://localhost:8080/api/v1/delayed/send?message=This%20is%20delayed&delayMs=5000"
```

### Send Message with 30 Second Delay
```bash
curl -X GET "http://localhost:8080/api/v1/delayed/send?message=Reminder%20after%2030s&delayMs=30000"
```

**Expected Flow:**
1. Message sent at time T
2. Message NOT delivered immediately
3. After delay period, message appears in queue
4. Consumer processes it after the delay
5. Check timestamps in logs to verify delay

**Use Cases:**
- Reminder systems
- Scheduled notifications
- Retry after delay
- Rate limiting

---

## 9. Dead Letter Queue (DLQ)

### Test DLQ - Normal Message
```bash
curl -X GET "http://localhost:8080/api/v1/dlq/test?message=This%20is%20a%20normal%20message"
```

**Expected Flow:**
1. Message sent to `queueWithDLQ`
2. Consumer processes successfully
3. Message acknowledged
4. DLQ NOT used

### Test DLQ - Error Message (Rejected)
```bash
curl -X GET "http://localhost:8080/api/v1/dlq/test?message=This%20has%20error%20in%20it"
```

**Expected Flow:**
1. Message sent to `queueWithDLQ`
2. Consumer detects "error" keyword
3. Message rejected (not requeued)
4. Message routed to `deadLetterQueue` (DLQ)
5. `DeadLetterQueueConsumer` processes it
6. Check logs for DLQ consumer warning

### Test DLQ - TTL Expiration
```bash
# Stop the application first (no consumer)
curl -X GET "http://localhost:8080/api/v1/dlq/test?message=TTL%20test"
# Wait 10 seconds (queue TTL)
# Start the application
# Check DLQ consumer logs
```

**Expected Flow:**
1. Message sent but not consumed
2. After 10 seconds (TTL), message expires
3. Dead letter exchange routes it to DLQ
4. DLQ consumer processes expired message

---

## 10. Monitoring & Verification

### Using RabbitMQ Management UI
1. Open: http://localhost:15672
2. Login: guest/guest
3. Navigate to:
   - **Queues** tab: See all queues, message counts, rates
   - **Exchanges** tab: See all exchanges and bindings
   - Click on queue name to see messages

### Checking Logs
```bash
# View application logs
tail -f logs/application.log

# Or check console output for:
# - "Message received -> ..."
# - "Sending message: ..."
# - "Order received from direct exchange: ..."
# - etc.
```

---

## Testing Scenarios

### Scenario 1: Message Flow Verification
1. Send message to Topic Exchange
2. Check RabbitMQ UI: message appears briefly in queue
3. Check logs: consumer processed it
4. Verify in RabbitMQ UI: queue is empty

### Scenario 2: Multiple Consumers (Load Balancing)
1. Run multiple instances of the application
2. Send 10 messages
3. Observe: messages distributed across instances (round-robin)

### Scenario 3: Error Handling
1. Send message with "error" keyword
2. Consumer rejects it
3. Message goes to DLQ
4. Verify in DLQ consumer logs

### Scenario 4: Priority Processing
1. Send 5 messages with different priorities (in random order)
2. Stop consuming (stop app)
3. Send all messages
4. Start consuming (start app)
5. Observe: high priority processed first

### Scenario 5: Broadcasting
1. Send one notification to Fanout Exchange
2. Observe: THREE consumer logs fire (email, SMS, push)
3. Verify: one message → three actions

---

## Troubleshooting

### No Messages Received?
- Check RabbitMQ is running: `docker ps`
- Check connection properties in application.properties
- Check RabbitMQ logs: `docker logs rabbitmq`
- Verify queue exists in Management UI

### Messages Not Routed?
- Check exchange bindings in Management UI
- Verify routing key matches binding
- Check exchange type matches your use case

### DLQ Not Working?
- Verify DLQ exchange and queue exist
- Check queue has DLX and DLK configured
- Look for configuration errors in logs

### Priority Not Working?
- Ensure queue has `x-max-priority` argument
- Priority must be 0-10
- Queue must be empty when priority is set

---

## Advanced Testing with Scripts

Create a test script `test-all.sh`:

```bash
#!/bin/bash

echo "Testing Basic Message..."
curl -X GET "http://localhost:8080/api/v1/publish?message=Test1"

echo "\nTesting JSON Message..."
curl -X POST http://localhost:8080/api/v1/publish/json \
  -H "Content-Type: application/json" \
  -d '{"id": 1, "name": "Test User", "nationality": "USA"}'

echo "\nTesting Priority Messages..."
curl -X GET "http://localhost:8080/api/v1/priority/send?message=Low&priority=1"
curl -X GET "http://localhost:8080/api/v1/priority/send?message=High&priority=10"

echo "\nTesting DLQ..."
curl -X GET "http://localhost:8080/api/v1/dlq/test?message=This%20has%20error"

echo "\nAll tests sent! Check logs for results."
```

Run with: `bash test-all.sh`

