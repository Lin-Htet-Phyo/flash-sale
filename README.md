FlashSale Backend Service
A high-concurrency, banking-grade backend service built with Java 17 and Spring Boot 3, designed to handle flash sale campaigns with strict consistency and security.

1. Project Overview
   This service manages user authentication (Email/Phone), flash sale campaigns with time-window constraints, and synchronized inventory management.

Key Tech Stack
Core: Java 17, Spring Boot 3

Database: PostgreSQL (Persistence)

Cache/Locking: Redis (High-performance stock check & Distributed locking)

Messaging: Transactional Outbox Pattern (Event-driven inventory sync)

Tools: Docker Compose, MapStruct, Lombok, Jakarta Validation

2. Architecture & Design Decisions
   Clean/Hexagonal Architecture
   The project is organized to separate business logic from external infrastructures (DB, Redis, Web).

Domain: Pure business logic and entities.

Application/Service: Orchestrates use cases (e.g., OrderService).

Infrastructure: Adapters for PostgreSQL, Redis, and External APIs.

Concurrency & Performance (Requirement 3.2 & 3.3)
To achieve 500+ TPS and handle multi-instance environments:

Distributed Locking: Uses Redis to prevent double-submits per userId.

Redis-First Stock Check: Stock is decreased in Redis first to shield the database from high traffic.

Pessimistic Locking: Database-level locking during the final stock deduction to ensure absolute correctness.

Stateless Design: All session and state data are moved to Redis/DB, allowing the service to scale horizontally.

3. Getting Started (Requirement 4)
   Prerequisites
   Docker & Docker Compose

Postman (for API testing)

Run with Docker

# Clone the repository
git clone https://github.com/Lin-Htet-Phyo/flash-sale.git
cd flash-sale

# Start all services (PostgreSQL, Redis, App)
docker-compose up -d

The application will be available at http://localhost:8080.

4. Main API Endpoints (Requirement 2.1 & 2.2)
   Authentication
   Method,Endpoint,Description
   POST,/api/auth/register,Register via Email/Phone (unified input)
   POST,/api/auth/verify-otp,Verify OTP (Mocked via logs/DB)
   POST,/api/auth/login,Login and receive JWT
   Flash Sale
   Method,Endpoint,Description
   GET,/api/flash-sales/active,Get items currently on sale
   POST,/api/orders,Place a flash sale order

5. Design Assumptions (Requirement 5)
   User Balance: Users are assumed to have a pre-existing balance in their accounts.

OTP: For this assignment, OTP codes are logged to the console/database rather than sent via a real SMS/Email gateway.

Inventory Sync: Inventory updates are "eventually consistent" via the Transactional Outbox Pattern to ensure the core ordering flow remains fast.

6. Business Rules Applied
   Time Window: Orders are only accepted if startTime < now < endTime.

Daily Limit: Each user is restricted to one flash sale purchase per day.

Atomic Transactions: Balance deduction, stock reduction, and order creation happen within a single ACID transaction.

7. Future Extensibility (Requirement 3.4)
   Dynamic Campaigns: Campaign configurations are fully DB-driven.

Refunds/Reversals: The system is designed to support transaction reversals (common in Core Banking).

Monitoring: Ready for integration with Prometheus/Grafana via Spring Actuator.

