# User Service

Microservice for managing user registration and profiles.

## Prerequisites

- **Java 25** or higher.
- **Maven 3.9** or higher.
- **PostgreSQL** installed and running locally.
- **Eureka Server** must be running at `http://localhost:8761`.

## Configuration

The configuration is located in `src/main/resources/application.yml`.

### Database Setup

By default, the service connects to:
- **URL:** `jdbc:postgresql://localhost:5432/user_db`
- **Username:** `postgre`
- **Password:** `postgres`

Ensure you have created the `user_db` database in your local PostgreSQL instance:
```sql
CREATE DATABASE user_db;
```

### Server
- **Port:** 8081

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
   java -jar target/user-service-1.0.0-SNAPSHOT.jar
   ```

3. **Verify:**
   - Check the Eureka dashboard at `http://localhost:8761`.
   - Test the API: `GET http://localhost:8081/api/v1/users` (via Gateway: `http://localhost:8080/api/v1/users`)
