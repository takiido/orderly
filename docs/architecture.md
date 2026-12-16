# Architecture

A short doc to understand why I made some decisions building Orderly and what I chose not to do.


## Why Saga Pattern

Orderly consists of 3 microservices:
- Inventory service
- Order service
- Payment service

Each of these three microservices has its own database (PostgreSQL in my case) and a common Message Bus which in this case is Apache Kafka. The problem is that one transaction can't cover all three databases, and that is exactly why Saga pattern is a good fit for this kind of projects. Moreover, I really enjoy the simplicity and beauty of __compensating actions__ concept. I call it "reverse domino" effect that cascades back the whole event list from the breakpoint. Short example:
payment fails → inventory releases the reserved stock → order changes state to _CANCELLED_

2PC pattern could solve this, but the complexity, performance issues, and blocking of 2PC made this pattern unviable in projects like Orderly.


## Why choreography?

Orderly uses __choreography__ to coordinate Saga pattern because:
1. There are only 3 microservices
2. Services can react independently to domain events and are relatively autonomous
3. No risk of creating a centralized dependency

### Choreography method trade-offs

1. Debugging needs tracing events across services.
2. Circular event dependencies can become problematic

Luckily this is just a demo project and I will not grow more services so these trade-offs are acceptable at this size.

### When to switch to orchestration

I would switch to orchestration method if:
1. The project grows more services (User, Shipping etc.)
2. The project has some conditional branches
3. Compensation logic becomes overcomplicated


## Why Kafka

When I was planning this project I had to choose between Apache Kafka and RabbitMQ. My choice went to Kafka because:
1. Kafka allows each service to consume events independently
2. Multiple services can react to the same event
3. Events can be replayed