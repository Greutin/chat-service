# Interesting Features & Architecture Decisions

## 🚀 Real-time Communication Architecture

### WebSocket with STOMP and SockJS
- **Bi-directional communication** using Spring WebSocket with STOMP protocol
- **JWT authentication** for WebSocket connections via custom `AuthChannelInterceptor`
- **Efficient message routing** using destination patterns (`/topic/conversations.{id}`)
- **Automatic reconnection** support with SockJS fallback options

### Kafka Integration for Message Processing
- **Async message persistence** - Messages are sent to Kafka for processing
- **Decoupled architecture** - WebSocket layer separated from persistence logic
- **Scalable consumers** - Multiple consumer instances can handle message processing
- **Exactly-once delivery** - Kafka ensures reliable message delivery

```java
// Message flow: Controller → Kafka → Consumer → DB + WebSocket
chatMessageProducer.sendMessage(req, convId, userId);
```

## 🎯 Smart Presence System

### Redis-Powered Presence Tracking
- **Online/offline status** with automatic TTL-based expiration
- **Typing indicators** with short TTL for real-time feedback
- **Efficient memory usage** - Redis keys automatically expire
- **Cluster-ready** - Redis supports horizontal scaling

```java
// Automatic online status refresh on any activity
presenceService.refreshOnline(userId);
```

## 🔐 Security Implementation

### JWT Authentication Across Protocols
- **Unified auth** - Same JWT tokens work for REST and WebSocket
- **WebSocket security** - JWT validation in CONNECT frames
- **Principal extraction** - Automatic user identification from JWT

```java
// WebSocket authentication in AuthChannelInterceptor
String token = authorization.substring(7);
Optional<String> username = jwtService.extractUsername(token);
```

### Fine-Grained Access Control
- **Conversation access validation** - Users can only access their conversations
- **Message-level security** - Automatic filtering based on authenticated user
- **Principal injection** - Spring Security automatically injects authentication

## 📊 Efficient Data Handling

### Pagination and Filtering
- **Spring Data pagination** - Efficient large dataset handling
- **Custom DTO projections** - Reduced data transfer
- **Smart filtering** - Automatic exclusion of current user from user lists

```java
// Paginated responses with sorting
Page<UserDTO> getAllUsers(UUID currentUserId, Pageable pageable)
```

### Real-time Notifications
- **Targeted messaging** - User-specific notifications via `/queue/` destinations
- **Conversation events** - Automatic notifications for new conversations
- **Typing indicators** - Real-time feedback without database persistence

```java
// User-specific notifications
messagingTemplate.convertAndSendToUser(userId.toString(), "/queue/conversations", response);
```

## 🧩 Modular Architecture

### Clear Separation of Concerns
- **Dedicated producers/consumers** - Separate Kafka message handling
- **Service layer abstraction** - Business logic separated from controllers
- **DTO separation** - Clean API boundaries with request/response objects

### Event-Driven Design
- **Kafka events** - `ChatMessageEvent` for cross-service communication
- **WebSocket events** - Structured event types for different actions
- **Redis events** - Presence and typing events for real-time updates

## ⚡ Performance Optimizations

### Connection Efficiency
- **WebSocket ping/pong** - Keepalive mechanism for connection maintenance
- **Redis TTL optimization** - Appropriate expiration times for different data types
- **Kafka batching** - Efficient message processing in batches

### Database Optimization
- **Pagination** - Avoid loading entire conversation history
- **Indexed queries** - Fast lookup of conversations and messages
- **Projection queries** - Only select necessary fields from database

## 🔍 Monitoring and Debugging

### Built-in Observability
- **Structured logging** - Clear log messages for debugging
- **Kafka consumer groups** - Monitor message processing progress
- **Redis key patterns** - Organized data structure for easy inspection

### Development Friendly
- **Swagger documentation** - Automatic API documentation
- **Test containers** - Integration testing with real components
- **Configuration flexibility** - Environment-based configuration

---

**This project showcases modern Java backend development with emphasis on real-time capabilities, scalability, and clean architecture.**

[Back to Main README](/README.md)