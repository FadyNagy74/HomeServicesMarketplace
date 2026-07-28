# Home Services Marketplace

A microservices-based marketplace connecting customers with home service professionals (plumbers, etc.), supporting booking, payments, and notifications.

## Architecture

This project consists of 7 Spring Boot microservices:

- **eureka-server**: Service registry for discovering and tracking microservices.
- **api-gateway**: Entry point routing client requests to the appropriate downstream services.
- **user-service**: Manages user registration, authentication, and profiles.
- **booking-service**: Handles scheduling, managing, and tracking service appointments.
- **professional-service**: Manages service professional profiles, their availability, and offerings.
- **payment-service**: Processes payments and manages financial transactions.
- **notification-service**: Sends alerts, emails, and messages to users and professionals.

## Prerequisites

- **JDK 17**
- **Maven**
- **Local PostgreSQL Server** (running on port 5432)
- **Local RabbitMQ Server** (running on port 5672)

## Database Setup

Before starting the services, you must manually create 5 distinct databases on your local PostgreSQL server. Open `psql` or **pgAdmin** and run the following queries (or create them via the UI):

```sql
CREATE DATABASE user_db;
CREATE DATABASE booking_db;
CREATE DATABASE professional_db;
CREATE DATABASE payment_db;
CREATE DATABASE notification_db;
```

### Table Schemas

Each microservice has an associated SQL file containing its schema. Please execute these scripts in their respective databases to create the necessary tables:

1.  **user_db**: Run `user-service/users.sql`
2.  **booking_db**: Run `booking-service/bookings.sql`
3.  **professional_db**: Run `professional-service/services.sql`
4.  **payment_db**: Run `payment-service/payment.sql`
5.  **notification_db**: Run `notification-service/notifications.sql`

**Note:** The applications are pre-configured to connect to these databases on `localhost:5432` with username `postgres` and password `postgres`. If your local PostgreSQL installation uses a different username or password, please update the application configuration files accordingly.

## RabbitMQ Setup

Install and run RabbitMQ locally using the official installer for your operating system, or via a package manager (e.g., Homebrew, Chocolatey). Ensure the server is running on `localhost:5672` with the default credentials (username: `guest`, password: `guest`).

## Running the Services

To compile and run the project, execute the following commands for each of the 7 services.

### Suggested Startup Order

For the system to function correctly, start the services in the following order:
1. `eureka-server`
2. `api-gateway`
3. The remaining services (`user-service`, `booking-service`, `professional-service`, `payment-service`, `notification-service`) can be started in any order.

### Starting Each Service

For every service, open a terminal, navigate to the service directory, package the application using Maven, and run the generated JAR file:

```bash
cd <service>
mvn clean package
java -jar target/<service-name>-0.0.1-SNAPSHOT.jar
```

For example, to start the `booking-service`:
```bash
cd booking-service
mvn clean package
java -jar target/booking-service-0.0.1-SNAPSHOT.jar
```
*(Repeat this process for the other 6 services, ensuring you adjust the directory and jar name accordingly.)*
