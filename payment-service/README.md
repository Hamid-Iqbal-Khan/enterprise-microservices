# Payment Service

Microservice for managing payments and payment processing.

## Prerequisites

- **Java 25** or higher.
- **Maven 3.9** or higher.
- **PostgreSQL** installed and running locally.
- **Eureka Server** must be running at `http://localhost:8761`.
- **Order Service** should be running to validate orders.

## Configuration

The configuration is located in `src/main/resources/application.yml`.

### Database Setup

By default, the service connects to:
- **URL:** `jdbc:postgresql://localhost:5432/payment_db`
- **Username:** `postgre`
- **Password:** `postgres`

Ensure you have created the `payment_db` database in your local PostgreSQL instance:
```sql
CREATE DATABASE payment_db;
```

### Server
- **Port:** 8083

### Inter-service Communication
- **Order Service Base URL:** `http://localhost:8082`

## Running Locally

1. **Build the service:**
   ```bash
   mvn clean install -DskipTests
   ```

2. **Run the service:**
   ```bash
   mvn spring-boot:run
   ```
   Alternatively, run the JAR file:
   ```bash
   java -jar target/payment-service-1.0.0-SNAPSHOT.jar
   ```

3. **Verify:**
   - Check the Eureka dashboard at `http://localhost:8761`.
   - Test the API: `GET http://localhost:8083/api/v1/payments` (via Gateway: `http://localhost:8080/api/v1/payments`)
