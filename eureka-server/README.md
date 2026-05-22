# Eureka Server

Service Discovery Server for the Enterprise Microservices Platform.

## Prerequisites

- **Java 25** or higher.
- **Maven 3.9** or higher.

## Configuration

The default configuration is located in `src/main/resources/application.yml`.
- **Port:** 8761
- **Eureka Dashboard:** [http://localhost:8761](http://localhost:8761)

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
   java -jar target/eureka-server-1.0.0-SNAPSHOT.jar
   ```

3. **Verify:**
   Access the Eureka dashboard at `http://localhost:8761` to ensure the server is up and running.
