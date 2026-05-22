package com.enterprise.payment_service.client;
import com.enterprise.payment_service.dto.OrderResponseDto;
import com.enterprise.payment_service.dto.ApiResponseDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

import java.util.Optional;
import java.util.UUID;

/**
 * OrderServiceClient — Inter-service communication via WebClient
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class OrderServiceClient {

    private final WebClient webClient;

    @Value("${order-service.base-url}")
    private String orderServiceBaseUrl;

    @Value("${order-service.api.get-order}")
    private String getOrderApiPath;

    /**
     * Validates if the order exists and retrieves its details.
     */
    public Optional<OrderResponseDto> getOrderById(UUID orderId) {
        String url = orderServiceBaseUrl + getOrderApiPath.replace("{orderId}", orderId.toString());

        log.debug("Calling Order Service: GET {}", url);

        try {
            // WebClient Fluent API
            ApiResponseDto<OrderResponseDto> response = webClient.get()
                    .uri(url)
                    .retrieve()
                    // Convert body to the generic wrapper
                    .bodyToMono(new ParameterizedTypeReference<ApiResponseDto<OrderResponseDto>>() {})
                    // .block() makes the non-blocking call BLOCK the current thread
                    // We use this because our current Service Layer is synchronous
                    .block();

            if (response != null && response.isSuccess() && response.getData() != null) {
                return Optional.of(response.getData());
            }
            return Optional.empty();

        } catch (WebClientResponseException.NotFound e) {
            log.warn("Order not found in Order Service: {}", orderId);
            return Optional.empty();
        } catch (WebClientResponseException e) {
            log.error("Order Service returned error: {} - {}", e.getStatusCode(), e.getResponseBodyAsString());
            return Optional.empty();
        } catch (Exception e) {
            log.error("Failed to connect to Order Service: {}", e.getMessage());
            return Optional.empty();
        }
    }
}
