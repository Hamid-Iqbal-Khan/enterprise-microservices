package com.enterprise.order_service.client;

import com.enterprise.order_service.dto.UserResponseDto;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.client.*;
import org.springframework.http.ResponseEntity;
import java.util.Optional;
import java.util.UUID;

/**
 * UserServiceClient — HTTP client for communicating with User Service
 * <p>
 * WHY a separate client class instead of calling RestTemplate directly
 * in the service layer?
 * <p>
 * 1. Single Responsibility — OrderService shouldn't know about URLs,
 *    HTTP calls, JSON parsing. That's this class's job.
 * <p>
 * 2. Testability — You can mock UserServiceClient in OrderService tests.
 *    No need to mock RestTemplate (which is more complex).
 * <p>
 * 3. Encapsulation — All User Service interaction logic is in ONE place.
 *    If User Service API changes, you change THIS class, not 10 places
 *    across OrderService.
 * <p>
 * 4. Resilience — We can add retry logic, circuit breakers, fallbacks here
 *    without touching the business logic.
 *
 * @Component: Makes this a Spring-managed bean (detected via component scan)
 * WHY not @Service? This is not a service. It's a client/infrastructure component.
 * @Component is more semantically correct here.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class UserServiceClient {

    private final RestTemplate restTemplate;

    @Value("${user-service.base-url}")
    private String userServiceBaseUrl;

    @Value("${user-service.api.get-user}")
    private String getUserApiPath;

    /**
     * Validate that a user exists and return user details
     * <p>
     * This method:
     * 1. Constructs the URL: <a href="http://localhost:8081/api/v1/users/">...</a>{userId}
     * 2. Makes a GET request
     * 3. Maps the JSON response to our local UserResponseDto
     * 4. Returns Optional (empty if the user has not found or error)
     * <p>
     * Why Optional?
     * Forces the caller to handle "user not found" explicitly.
     * No null checks are scattered everywhere.
     *
     * @param userId The UUID of the user to validate
     * @return Optional containing UserResponseDto if the user exists
     */
    public Optional<UserResponseDto> getUserById(UUID userId) {
        String url = userServiceBaseUrl + getUserApiPath;
        url = url.replace("{userId}", userId.toString());

        log.debug("Calling User Service: GET {}", url);

        try {
            // RestTemplate.exchange():
            // - String.class: We expect the response body to be a JSON string
            //   WHY string first? We'll parse it manually to handle the nested
            //   ApiResponseWrapper structure.
            ResponseEntity<String> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,     // No request body for GET
                    String.class
            );

            log.debug("User Service responded with status: {}", response.getStatusCode());

            if (response.getStatusCode() == HttpStatus.OK && response.getBody() != null) {
                // Parse the JSON response manually using Jackson
                // WHY manual parsing? The response has a nested structure:
                // {
                //   "success": true,
                //   "data": { "id": "...", "firstName": "...", ... }
                // }
                // RestTemplate's built-in mapping would struggle with this nesting.
                ObjectMapper mapper = new ObjectMapper();
                JsonNode root = mapper.readTree(response.getBody());

                if (root.has("data") && !root.get("data").isNull()) {
                    JsonNode userData = root.get("data");
                    UserResponseDto userDto = mapper.treeToValue(userData, UserResponseDto.class);
                    return Optional.of(userDto);
                }
            }

            return Optional.empty();

        } catch (HttpClientErrorException.NotFound e) {
            // 404 from User Service — user doesn't exist
            log.warn("User not found in User Service: {}", userId);
            return Optional.empty();

        } catch (ResourceAccessException e) {
            // Connection timeout or refused — User Service is down
            log.error("User Service is unreachable: {}", e.getMessage());
            return Optional.empty();

        } catch (HttpStatusCodeException e) {
            // Any other HTTP error from User Service
            log.error("User Service returned error: {} - {}",
                    e.getStatusCode(), e.getResponseBodyAsString());
            return Optional.empty();

        } catch (Exception e) {
            // Catch-all: JSON parsing error, etc.
            log.error("Error communicating with User Service: {}", e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Simplified version using exchange with proper type mapping
     * <p>
     * UPDATE: Let me show you a better approach using ParameterizedTypeReference
     * which handles nested generics properly
     */
    public Optional<UserResponseDto> getUserByIdImproved(UUID userId) {
        String url = userServiceBaseUrl + getUserApiPath;
        url = url.replace("{userId}", userId.toString());

        log.debug("Calling User Service: GET {}", url);

        try {
            // ParameterizedTypeReference preserves generic type information
            // at runtime — critical for nested generics like ApiResponseDto<UserData>
            ResponseEntity<ApiResponseWrapper> response = restTemplate.exchange(
                    url,
                    HttpMethod.GET,
                    null,
                    new ParameterizedTypeReference<ApiResponseWrapper>() {}
            );

            if (response.getBody() != null && response.getBody().success()
                    && response.getBody().data() != null) {

                log.debug("User Service call successful, mapping data: {}", response.getBody().data());

                // Convert the raw LinkedHashMap to our UserResponseDto
                ObjectMapper mapper = new ObjectMapper();
                mapper.findAndRegisterModules(); // Support for Java 8 date/time types
                // Ignore unknown fields to prevent crashes if User Service adds new fields
                mapper.configure(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
                
                UserResponseDto userDto = mapper.convertValue(
                        response.getBody().data(),
                        UserResponseDto.class
                );
                log.debug("Successfully mapped to UserResponseDto: {}", userDto);
                return Optional.of(userDto);
            }

            log.warn("User Service response was unsuccessful or data was null: {}", response.getBody());

            return Optional.empty();

        } catch (HttpClientErrorException.NotFound e) {
            log.warn("User not found: {}", userId);
            return Optional.empty();
        } catch (ResourceAccessException e) {
            log.error("User Service unavailable: {}", e.getMessage());
            return Optional.empty();
        } catch (Exception e) {
            log.error("Error calling User Service: {}", e.getMessage());
            return Optional.empty();
        }
    }

    /**
     * Inner record to match User Service's API response structure
     * <p>
     * Note: This is a simplified version matching ApiResponseDto's shape
     */
    private record ApiResponseWrapper(
            boolean success,
            String message,
            Object data,
            String timestamp
    ) {}
}
