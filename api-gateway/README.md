# API Gateway

API Gateway for the Enterprise Microservices Platform. It acts as the central entry point and routes requests to the appropriate microservices.

## Prerequisites

- **Java 25** or higher.
- **Maven 3.9** or higher.
- **Eureka Server** must be running at `http://localhost:8761`.

## Configuration

The default configuration is located in `src/main/resources/application.yml`.
- **Port:** 8080

### Routes:
- `/api/v1/users/**` -> `user-service`
- `/api/v1/orders/**` -> `order-service`
- `/api/v1/payments/**` -> `payment-service`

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
   java -jar target/api-gateway-1.0.0-SNAPSHOT.jar
   ```

3. **Verify:**
   Check the Eureka dashboard at `http://localhost:8761`. The `api-gateway` should appear in the list of registered instances.
