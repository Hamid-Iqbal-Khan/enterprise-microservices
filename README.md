# Enterprise Microservices Platform 🚀

Welcome to the **Enterprise Microservices Platform**! This project is a production-grade demonstration of a microservices architecture built with **Java 21**, **Spring Boot 3.4.3**, and **Spring Cloud**.

This guide is designed for **beginner software engineers**. We will walk through the code line-by-line, explain the architecture, and show you how to run and test everything.

---

## 🏗 Architecture Overview

Instead of one giant application, we have split the system into smaller, specialized services:

1.  **Eureka Server**: The "Phonebook" of our system. Every service registers here so they can find each other.
2.  **API Gateway**: The "Front Door". All requests from the outside world come here first.
3.  **User Service**: Manages user profiles (Database: PostgreSQL).
4.  **Order Service**: Manages customer orders. It talks to the User Service to validate users.
5.  **Payment Service**: Processes payments for orders. It talks to the Order Service to validate amounts.

---

## 🛠 Prerequisites

Before we start, ensure you have:
- **Java 21** installed (Project is configured for Java 21).
- **Maven 3.9+** installed.
- **PostgreSQL** running on `localhost:5432` (or use Docker).
- A tool to test APIs (like **Postman**, **Insomnia**, or just **cURL**).

---

## 📖 Code Walkthrough: Line-by-Line

Let's look at how a microservice is built, using the **User Service** as our primary example.

### 1. The Controller (The API Layer)
File: `user-service/src/main/java/com/enterprise/userservice/controller/UserController.java`

```java
@RestController // 1. Tells Spring this class handles HTTP requests (like GET, POST)
@RequestMapping("/api/v1/users") // 2. All URLs in this class start with this path
public class UserController {

    private final UserService userService; // 3. The "Business Logic" layer we depend on

    // 4. Constructor Injection: Spring automatically provides the UserService
    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping // 5. Handles POST requests to /api/v1/users (Registration)
    public ResponseEntity<ApiResponseDto<UserResponseDto>> createUser(
            @Valid @RequestBody UserRequestDto requestDto // 6. @Valid checks if data is correct; @RequestBody reads JSON
    ) {
        // 7. Ask the service layer to actually create the user
        UserResponseDto createdUser = userService.createUser(requestDto);

        // 8. Return 201 Created status with a success message
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponseDto.success("User registered successfully", createdUser));
    }
}
```

### 2. The Service (The Logic Layer)
File: `user-service/src/main/java/com/enterprise/userservice/service/impl/UserServiceImpl.java`

```java
@Service // 1. Marks this as a "Service" component for Spring to manage
@Transactional // 2. Ensures database operations are "All or Nothing" (Atomic)
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository; // 3. The "Database" layer

    @Override
    public UserResponseDto createUser(UserRequestDto requestDto) {
        // 4. Check if user already exists
        if (userRepository.existsByEmail(requestDto.getEmail())) {
            throw new UserAlreadyExistsException("Email already taken");
        }

        // 5. Convert DTO (Data Transfer Object) to Entity (Database Model)
        User user = User.builder()
                .firstName(requestDto.getFirstName())
                .lastName(requestDto.getLastName())
                .email(requestDto.getEmail())
                .build();

        // 6. Save to the database
        User savedUser = userRepository.save(user);

        // 7. Convert saved Entity back to DTO for the response
        return mapToResponseDto(savedUser);
    }
}
```

### 3. The Repository (The Data Layer)
File: `user-service/src/main/java/com/enterprise/userservice/repository/UserRepository.java`

```java
@Repository
public interface UserRepository extends JpaRepository<User, UUID> {
    // 1. We don't write SQL! Spring generates it from the method name.
    // findByEmail -> SELECT * FROM users WHERE email = ?
    Optional<User> findByEmail(String email);

    // existsByEmail -> SELECT COUNT(*) > 0 FROM users WHERE email = ?
    boolean existsByEmail(String email);
}
```

---

## 🚀 How to Run the Services

Follow these steps in order (order is important!):

### Step 1: Build the Project
Open your terminal in the root folder and run:
```bash
mvn clean install -DskipTests
```

### Step 2: Start Eureka Server (Port 8761)
```bash
cd eureka-server
mvn spring-boot:run
```
*Wait until you see "Started EurekaServerApplication".*

### Step 3: Start Infrastructure & Services
Open a NEW terminal for each:

1.  **API Gateway** (Port 8080):
    ```bash
    cd api-gateway
    mvn spring-boot:run
    ```
2.  **User Service** (Port 8081):
    ```bash
    cd user-service
    mvn spring-boot:run
    ```
3.  **Order Service** (Port 8082):
    ```bash
    cd order-service
    mvn spring-boot:run
    ```
4.  **Payment Service** (Port 8083):
    ```bash
    cd payment-service
    mvn spring-boot:run
    ```

---

## 🧪 Testing the APIs
---
            
### 🟢 Method 1: Swagger UI (Recommended)
Swagger UI provides a visual interface to test all your APIs without writing any code or cURL commands.

#### Step-by-Step Swagger Testing Guide:

1.  **Access the Gateway Swagger**: Open [http://localhost:8080/swagger-ui.html](http://localhost:8080/swagger-ui.html) in your browser.
2.  **Select a Service**: In the top-right corner, you will see a dropdown menu labeled **"Select a definition"**.
    *   Choose **User Service** to manage users.
    *   Choose **Order Service** to manage orders.
    *   Choose **Payment Service** to manage payments.

#### Full End-to-End Test Flow:

**A. Create a User (User Service)**
1.  Select **User Service** from the dropdown.
2.  Expand the `POST /api/v1/users` section.
3.  Click **"Try it out"**.
4.  Use this sample JSON in the Request Body:
    ```json
    {
      "firstName": "John",
      "lastName": "Doe",
      "email": "john.doe@example.com",
      "password": "Password123!",
      "phoneNumber": "+1234567890"
    }
    ```
5.  Click **"Execute"**. 
6.  **Important**: Copy the `"id"` from the Response body (e.g., `1`). This is your `USER_ID`.

**B. Create an Order (Order Service)**
1.  Switch the dropdown to **Order Service**.
2.  Expand `POST /api/v1/orders`.
3.  Click **"Try it out"**.
4.  Paste this JSON, replacing `USER_ID_HERE` with the ID you copied:
    ```json
    {
      "userId": "USER_ID_HERE",
      "items": [
        {
          "productName": "Laptop",
          "productCode": "LAP-001",
          "quantity": 1,
          "unitPrice": 1200.00
        }
      ],
      "notes": "Fast delivery requested"
    }
    ```
5.  Click **"Execute"**.
6.  **Important**: Copy the `"id"` from the Response body (e.g., `1`). This is your `ORDER_ID`.

**C. Process a Payment (Payment Service)**
1.  Switch the dropdown to **Payment Service**.
2.  Expand `POST /api/v1/payments`.
3.  Click **"Try it out"**.
4.  Paste this JSON, replacing `ORDER_ID_HERE` with the ID you copied:
    ```json
    {
      "orderId": ORDER_ID_HERE,
      "amount": 1200.00,
      "paymentMethod": "CREDIT_CARD"
    }
    ```
5.  Click **"Execute"**.
6.  You should see a successful payment response!

---

### 🔵 Method 2: cURL Commands
If you prefer the command line, use the **API Gateway (Port 8080)** to talk to all services.

#### 1. Create a User (User Service)
```bash
curl -X POST http://localhost:8080/api/v1/users \
-H "Content-Type: application/json" \
-d '{
  "firstName": "John",
  "lastName": "Doe",
  "email": "john.doe@example.com",
  "password": "Password123!",
  "phoneNumber": "+1234567890"
}'
```
*Copy the `"id"` from the response.*

#### 2. Create an Order (Order Service)
*Replace `USER_ID_HERE` with the ID from Step 1.*
```bash
curl -X POST http://localhost:8080/api/v1/orders \
-H "Content-Type: application/json" \
-d '{
  "userId": "USER_ID_HERE",
  "notes": "Deliver to front door",
  "items": [
    {
      "productName": "Laptop",
      "productCode": "LAP-001",
      "quantity": 1,
      "unitPrice": 1200.00
    }
  ]
}'
```
*Copy the `"id"` from the response (this is the Order ID).*

#### 3. Process a Payment (Payment Service)
*Replace `ORDER_ID_HERE` with the ID from Step 2.*
```bash
curl -X POST http://localhost:8080/api/v1/payments \
-H "Content-Type: application/json" \
-d '{
  "orderId": "ORDER_ID_HERE",
  "amount": 1200.00,
  "paymentMethod": "CREDIT_CARD"
}'
```

---

## 🔍 Key Microservices Concepts in this Project

-   **Service Discovery**: Services find each other using names (like `user-service`) instead of hardcoded IP addresses.
-   **Routing**: The Gateway routes `/api/v1/users/**` to the User Service automatically.
-   **Inter-Service Communication**:
    -   **Order Service** calls **User Service** to make sure the user is real.
    -   **Payment Service** calls **Order Service** to check the total amount.
-   **Centralized Configuration**: All settings are managed in `application.yml` files.
-   **Standardized Responses**: Every API returns the same JSON structure (`ApiResponseDto`) for consistency.

---

Happy Coding! If you have questions, look at the comments in the code—they are written just for you! 👨‍💻👩‍💻
