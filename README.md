# Spring Boot Kafka Microservice Example

This example project demonstrates a microservice architecture using Spring Boot, Apache Kafka, and an observability stack.

## 🎯 Objectives

This project demonstrates:

- ✅ **Microservice Architecture**: Service decomposition and communication
- ✅ **Event-Driven Design**: Asynchronous processing with Kafka
- ✅ **Observability**: Standard monitoring and logging
- ✅ **Containerization**: Docker best practices
- ✅ **Configuration Management**: Environment-based configuration
- ✅ **Documentation**: API documentation best practices


## 🏗️ Architecture Overview

This project demonstrates an event-driven microservice architecture with the following components:

```
┌─────────────────┐    Kafka Topic      ┌──────────────────────┐
│ Notification    │  ──────────────►    │ Notification         │
│ Gateway         │   "notifications"   │ Dispatcher           │
│ (Producer)      │                     │ (Consumer)           │
│ Port: 8080      │                     │ Port: 8081           │
└─────────────────┘                     └──────────────────────┘
         │                                         │
         └─────────── common-lib ──────────────────┘
                   (Shared DTOs & Models)
```

### Services

- **notification-gateway**: REST API service that receives notification requests and publishes them to Kafka
- **notification-dispatcher**: Consumer service that processes notification events from Kafka
- **common-lib**: Shared library containing DTOs and common models
- **Observability Stack**: Prometheus, Grafana, Loki, and Promtail for monitoring and logging

## 🏷️ Technologies Used

- **Framework**: Spring Boot 3.5.5
- **Language**: Java 17
- **Message Broker**: Apache Kafka 4.1.0
- **Build Tool**: Gradle
- **Containerization**: Docker & Docker Compose
- **Monitoring**: Prometheus, Grafana, Loki, Promtail
- **Documentation**: OpenAPI 3 / Swagger

## 🚀 Quick Start

### Prerequisites

- Java 17+
- Docker & Docker Compose
- Gradle (optional, using wrapper)

### Running the Application

1. **Clone the repository**
   ```bash
   git clone <repository-url>
   cd spring-boot-kafka-microservice-example
   ```

2. **Start all services with Docker Compose**
   ```bash
   docker-compose up -d
   ```

3. **Verify services are running**
   ```bash
   docker-compose ps
   ```

### 🎯 Testing the System

**Send a notification via REST API:**

```bash
curl -X POST http://localhost:8080/api/notifications \
  -H "Content-Type: application/json" \
  -d '{
    "type": "EMAIL",
    "to": "user@example.com",
    "message": "Hello from Spring Boot Kafka!"
  }'
```

**Expected Response:**
```json
{
  "id": "generated-uuid",
  "message": "Notification queued successfully",
  "timestamp": "2025-09-22T10:30:00Z"
}
```

The notification will be:
1. Received by the **notification-gateway**
2. Published to Kafka topic `notifications`
3. Consumed by **notification-dispatcher**
4. Processed based on notification type (EMAIL, WEB, PUSH)

## 🔧 Services Configuration

### notification-gateway (Port 8080)
- **Purpose**: REST API for receiving notification requests
- **Tech Stack**: Spring Boot, Spring WebFlux, Kafka Producer
- **Health Check**: `http://localhost:8080/actuator/health`
- **API Documentation**: Swagger UI available at startup (`http://localhost:8080/swagger-ui/index.html`)

### notification-dispatcher (Port 8081)
- **Purpose**: Kafka consumer for processing notifications
- **Tech Stack**: Spring Boot, Kafka Consumer, Strategy Pattern
- **Health Check**: `http://localhost:8081/actuator/health`
- **Processing**: Supports EMAIL, WEB, and PUSH notification types

### Kafka (Port 9092)
- **Broker**: Apache Kafka 4.1.0
- **Topic**: `notifications` (auto-created)
- **UI**: Kafdrop available at `http://localhost:9000`

## 📊 Observability & Monitoring

Access the monitoring stack:

| Service    | URL                      | Credentials    | Purpose                    |
|------------|--------------------------|----------------|----------------------------|
| Grafana    | http://localhost:3000    | admin/admin123 | Dashboards & Visualization |
| Prometheus | http://localhost:9090    | -              | Metrics Collection         |
| Kafdrop    | http://localhost:9000    | -              | Kafka Topic Browser        |

### 🔍 What's Being Monitored

- **Application Metrics**: JVM, HTTP requests, custom business metrics
- **Kafka Metrics**: Producer/consumer lag, throughput, error rates
- **System Metrics**: CPU, memory, disk usage
- **Logs**: Centralized logging with structured JSON format

### 📈 Key Metrics

- HTTP request latency and throughput
- Kafka message production/consumption rates
- Error rates and exception tracking
- JVM performance metrics

## 🛠️ Development

### Building the Application

```bash
# Build all modules
./gradlew build

# Build specific module
./gradlew :notification-gateway:build
./gradlew :notification-dispatcher:build
```

### Local Development (without Docker)

1. **Start Kafka locally**
   ```bash
   docker-compose up -d kafka kafdrop
   ```

2. **Run services with Gradle**
   ```bash
   # Terminal 1 - Gateway
   ./gradlew :notification-gateway:bootRun
   
   # Terminal 2 - Dispatcher
   ./gradlew :notification-dispatcher:bootRun
   ```

## 🔧 Configuration

### Environment Variables

| Variable           | Default Value   | Description                    |
|--------------------|-----------------|--------------------------------|
| `KAFKA_BOOTSTRAP`  | `kafka:9092`    | Kafka broker connection string |
| `NOTIFICATIONS_TOPIC` | `notifications` | Kafka topic name            |

### Application Properties

Services use `application.yml` for configuration with Spring profiles support.


