# RabbitMQ Exchange Types - Deep Dive

## 1. Topic Exchange

### What is it?
Topic exchanges route messages to queues based on pattern matching between routing key and binding pattern.

### When to Use?
- Need flexible routing based on multiple criteria
- Messages should reach multiple queues based on patterns
- Publish-subscribe with filtering

### Patterns
- `*` (star) - matches exactly one word
- `#` (hash) - matches zero or more words
- Words are separated by dots (.)

### Examples in This Project
- Exchange: `myExchange`
- Routing Keys: `myRoutingKey`, `myJsonRoutingKey`
- Queue bindings use exact match, but can use wildcards

### Real-World Use Cases
- Logging systems: `log.error.database`, `log.warning.auth`
- Event routing: `order.created.payment`, `order.shipped.notification`
- Multi-tenant systems: `tenant1.orders`, `tenant2.payments`

### Configuration
```java
TopicExchange exchange = new TopicExchange("myExchange");
Binding binding = BindingBuilder.bind(queue())
    .to(exchange())
    .with("myRoutingKey");
```

---

## 2. Direct Exchange

### What is it?
Direct exchanges deliver messages to queues based on exact routing key match.

### When to Use?
- Point-to-point messaging
- Each message should go to specific queue(s)
- Simple, straightforward routing

### Characteristics
- Fast and efficient
- Exact matching only
- One-to-one or one-to-many with same routing key

### Examples in This Project
- Exchange: `directExchange`
- Queues: `orderQueue`, `paymentQueue`
- Routing Keys: `order`, `payment`

### Real-World Use Cases
- Task distribution: specific task types to specific workers
- Service-to-service communication
- Command routing in CQRS pattern
- Order processing pipeline

### Configuration
```java
DirectExchange exchange = new DirectExchange("directExchange");
Binding binding = BindingBuilder.bind(orderQueue())
    .to(exchange())
    .with("order");
```

---

## 3. Fanout Exchange

### What is it?
Fanout exchanges broadcast messages to ALL bound queues, ignoring routing keys.

### When to Use?
- Broadcasting messages to multiple consumers
- All listeners need same message
- Pub-sub pattern where everyone gets notified

### Characteristics
- Fastest exchange type (no routing logic)
- Ignores routing key completely
- Perfect for event broadcasting

### Examples in This Project
- Exchange: `fanoutExchange`
- Queues: `emailQueue`, `smsQueue`, `notificationQueue`
- When notification sent, all three queues receive it

### Real-World Use Cases
- Multi-channel notifications (email, SMS, push)
- Cache invalidation across multiple services
- Broadcasting system-wide events
- Real-time updates to multiple dashboards
- Fan-out for parallel processing

### Configuration
```java
FanoutExchange exchange = new FanoutExchange("fanoutExchange");
Binding binding = BindingBuilder.bind(emailQueue())
    .to(exchange());
// No routing key needed!
```

---

## 4. Headers Exchange

### What is it?
Headers exchanges route based on message header attributes rather than routing keys.

### When to Use?
- Routing based on multiple attributes
- Complex routing logic
- Metadata-based routing

### Matching Strategies
- **x-match: all** - All specified headers must match
- **x-match: any** - At least one header must match

### Examples in This Project
- Exchange: `headersExchange`
- PDF Queue: Matches headers `{format: "pdf", type: "document"}` (all match)
- Image Queue: Matches header `{format: "image"}` (any match)

### Real-World Use Cases
- Content-based routing (file type, format, size)
- Multi-criteria message filtering
- Complex business rule routing
- Document processing systems
- Media file routing

### Configuration
```java
HeadersExchange exchange = new HeadersExchange("headersExchange");

Map<String, Object> headers = new HashMap<>();
headers.put("format", "pdf");
headers.put("type", "document");

Binding binding = BindingBuilder.bind(pdfQueue())
    .to(exchange())
    .whereAll(headers).match();
```

---

## Comparison Table

| Feature | Topic | Direct | Fanout | Headers |
|---------|-------|--------|--------|---------|
| Routing Key | Pattern match | Exact match | Ignored | N/A |
| Performance | Medium | Fast | Fastest | Slowest |
| Complexity | Medium | Low | Very Low | High |
| Flexibility | High | Low | None | Very High |
| Best For | Multi-criteria routing | Simple routing | Broadcasting | Complex rules |

---

## Choosing the Right Exchange

### Use **Direct** when:
- Simple routing needs
- Performance is critical
- One message → one/few specific queues

### Use **Topic** when:
- Need pattern-based routing
- Subscribers interested in message subsets
- Hierarchical/categorical routing

### Use **Fanout** when:
- Everyone needs the message
- Broadcasting events
- Maximum performance for pub-sub

### Use **Headers** when:
- Routing based on message metadata
- Complex routing rules
- Multiple criteria routing
- Routing key is insufficient

---

## Default Exchange

RabbitMQ has a **default exchange** (empty string "") which is a Direct Exchange.
- Every queue is automatically bound to it with queue name as routing key
- Used when you send directly to a queue without specifying exchange

## Exchange Properties

### Durable
- Exchange survives broker restart
- All exchanges in this project are durable

### Auto-delete
- Exchange deleted when last queue unbound
- Not used in this project (false by default)

### Internal
- Cannot be used by publishers directly
- Used for exchange-to-exchange bindings
- Advanced use case

