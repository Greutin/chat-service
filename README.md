# Real Time Chat

**Project Description:**
This project is a portfolio/demo application showcasing Java skills. It implements a real-time chat system with WebSocket, user registration, authentication (JWT), online/offline status, and "typing..." notifications. The backend handles both authentication and messaging functionalities, using Redis for presence tracking and Kafka for message persistence and distribution.

---

## 🔹 Technologies

* Java 23+
* Spring Boot
* Spring Security (JWT)
* Spring WebSocket + STOMP + SockJS
* Spring Data JPA / Hibernate
* PostgreSQL
* Gradle
* Lombok
* Redis (used for online/offline presence and typing indicators)
* Kafka (used for message persistence and real-time notifications)
* Prometheus (metrics collection)
* Docker & Docker Compose

---

## 🔹 Architecture Overview

### Key Components:

- **Authentication Service**: Handles user registration, login, and JWT token management
- **WebSocket Gateway**: Manages real-time connections and message routing
- **Message Processing**: Kafka-based async processing for message persistence
- **Presence Service**: Redis-powered online status and typing indicators
- **API Layer**: REST endpoints for chat management and user operations

---

## 🔹 Installation and Run

### 1. Clone the repository

```bash
git clone https://github.com/Greutin/real-time-chat.git
cd real-time-chat
```

### 2. Configure environment

Create a `.env` file at the root of the project (example available in `.env.example`).
This file contains variables like database URL, username, password, and JWT secret.

Example `.env` content:

```env
# Database
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/chat_db
SPRING_DATASOURCE_USERNAME=user
SPRING_DATASOURCE_PASSWORD=password

# JWT
JWT_SECRET=your_jwt_secret
JWT_ACCESS_EXPIRATION=900
JWT_REFRESH_EXPIRATION=604800

# Kafka
KAFKA_BOOTSTRAP_SERVERS=localhost:9092
KAFKA_TOPIC_MESSAGES=chat-messages

# Redis
REDIS_HOST=localhost
REDIS_PORT=6379
```

### 3. Build and Run

```bash
./gradlew clean build
./gradlew bootRun
```

### 4. Docker (optional)

```bash
docker-compose up -d
```

> Make sure the `.env` file exists if you use Docker. It will override default configuration.

This will start:

- PostgreSQL database
- Redis for presence tracking
- Kafka for message processing
- Zookeeper (for Kafka)
- The chat application

---

## 🔹 API

### Authentication

| Method | Path                    | Description               |
|--------|-------------------------|---------------------------|
| POST   | /api/auth/login         | Login user and return JWT |
| POST   | /api/auth/register      | Register new user         |
| POST   | /api/auth/refresh       | Refresh JWT tokens        |
| POST   | /api/auth/reset/request | Request password reset    |
| POST   | /api/auth/reset/confirm | Confirm password reset    |

### User Management Endpoints

| Method  | Path         | Description                 | JWT Required |
|---------|--------------|-----------------------------|--------------|
| GET     | `/api/users` | Get paginated list of users | ✅            |

### Conversation Endpoints

| Method | Path                                           | Description               | JWT Required |
|--------|------------------------------------------------|---------------------------|--------------|
| GET    | `/api/conversations/{conversationId}/messages` | Get conversation messages | ✅            |
| POST   | `/api/conversations`                           | Create new conversation   | ✅            |
| GET    | `/api/conversations`                           | Get user's conversations  | ✅            |

### WebSocket

* Endpoint: `/ws/chat`
* Protocol: STOMP + SockJS

**Message Mappings:**
- `/app/chat/{convId}` - Send a message to a conversation
- `/app/typing/{convId}` - Send typing indicator
- `/app/ping` - Refresh online status

**Subscription Destinations:**
- `/topic/conversations.{conversationId}` - Receive new messages
- `/topic/typing.{conversationId}` - Receive typing indicators
- `/queue/conversations` - Receive conversation notifications (user-specific)

---

## 🔹 Security

* JWT for authentication and authorization
* Spring Security + AuthorizationManager for message-level security
* CSRF disabled for REST; WebSocket uses JWT in CONNECT frame

---

## 🔹 Message Flow Architecture

1. **Client Connection**: Clients connect via WebSocket with JWT authentication
2. **Message Publishing**: Messages are sent to Kafka for async processing
3. **Message Persistence**: Consumers save messages to PostgreSQL
4. **Real-time Distribution**: Notifications are sent to relevant clients via WebSocket
5. **Presence Tracking**: Redis tracks online status and typing indicators

---

## 🔹 Monitoring and Metrics

The application includes built-in metrics collection for Prometheus:

- WebSocket connection counts
- Message processing latency
- API endpoint performance
- User presence statistics
- Kafka consumer metrics

Access metrics at: `/actuator/prometheus`

---

## 🔹 Testing

* Unit tests: `src/test/java`
* Integration tests: use MockMvc or TestRestTemplate
* Run tests:

```bash
./gradlew test
```

The test suite includes:
- Unit tests for services and components
- Integration tests with Testcontainers
- WebSocket message testing
- Security layer validation

---

## 🔹 Build and Deployment

Build the application:

```bash
./gradlew clean build
```

Run as standalone JAR:

```bash
java -jar build/libs/real-time-chat-0.0.1-SNAPSHOT.jar
```

Deploy with Docker:

```bash
docker build -t chat-app .
docker run -p 8080:8080 --env-file .env chat-app
```

---

## 🔹 API Documentation

Interactive API documentation is available at:
- Swagger UI: `/swagger-ui.html`
- OpenAPI spec: `/v3/api-docs`

---

## 🔹 Contacts / Support

* Author: Denis Bakanov
* Email: [bakanovden@gmail.com](mailto:bakanovden@gmail.com)
* GitHub: [Greutin](https://github.com/Greutin)

---

## 🔹 Learn More

For detailed information about the architecture and interesting features, see [FEATURES.md](FEATURES.md).

---