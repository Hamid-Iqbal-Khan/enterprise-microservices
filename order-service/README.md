# Order Service

Microservice for managing orders and order processing.

## Prerequisites

- **Java 25** or higher.
- **Maven 3.9** or higher.
- **PostgreSQL** installed and running locally.
- **Eureka Server** must be running at `http://localhost:8761`.
- **User Service** should be running to validate users.

## Configuration

The configuration is located in `src/main/resources/application.yml`.

### Database Setup

By default, the service connects to:
- **URL:** `jdbc:postgresql://localhost:5432/order_db`
- **Username:** `postgre`
- **Password:** `postgres`

Ensure you have created the `order_db` database in your local PostgreSQL instance:
```sql
CREATE DATABASE order_db;
```

### Server
- **Port:** 8082

### Inter-service Communication
- **User Service Base URL:** `http://localhost:8081`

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
   java -jar target/order-service-1.0.0-SNAPSHOT.jar
   ```

3. **Verify:**
   - Check the Eureka dashboard at `http://localhost:8761`.
   - Test the API: `GET http://localhost:8082/api/v1/orders` (via Gateway: `http://localhost:8080/api/v1/orders`)
