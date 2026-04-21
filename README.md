# Chat Microservices Project

A modern, scalable chat application built using a microservices architecture with **Spring Boot**, **Spring Cloud**, and **Kafka**.

## 🏗 Architecture Overview

This project consists of several microservices, each responsible for a specific domain:

-   **Eureka Service**: Service discovery and registration.
-   **Config Service**: Centralized configuration management.
-   **API Service (Gateway)**: Entry point for all client requests, providing routing and security.
-   **User Service**: Manages user profiles, authentication, and authorization.
-   **Chat Service**: Handles real-time messaging, conversations, and WebSocket connections.
-   **Log Service**: Asynchronous logging service consuming events from Kafka.

## 🛠 Tech Stack

-   **Backend**: Java 17+, Spring Boot 3.x
-   **Microservices**: Spring Cloud (Eureka, Gateway, Config, OpenFeign)
-   **Messaging**: Apache Kafka
-   **Database**: PostgreSQL / MySQL (Hibernate/JPA)
-   **Real-time**: WebSockets (STOMP)
-   **Containerization**: Docker & Docker Compose

## 🚀 Getting Started

### Prerequisites

-   Java 17 or higher
-   Maven 3.8+
-   Docker and Docker Compose

### Running the Infrastructure

Start the required infrastructure (Kafka, etc.) using Docker Compose:

```bash
docker-compose up -d
```

### Running the Services

You can run all services using the provided automation scripts:

```bash
# To run all services
./run_all.sh

# Or to run specific services
./run_services.sh
```

Ensure the services are started in the correct order:
1. `eureka-service`
2. `config-service`
3. Other business services (`user-service`, `chat-service`, `log-service`)
4. `api-service` (Gateway)

## 📡 API Endpoints & Access

Once the application is running, the services are accessible through the API Gateway:

-   **API Gateway**: `http://localhost:8080`
-   **User Service Routes**: `/user/**`
-   **Chat Service Routes**: `/chat/**`
-   **Front-end (Expected)**: `http://localhost:5173` (Configured in CORS)

## 🔧 Configuration

Centralized configuration is handled by the **Config Service** (port `8888`). Service discovery is managed by **Eureka** (port `8761`).

## 📝 License

This project is licensed under the MIT License.
