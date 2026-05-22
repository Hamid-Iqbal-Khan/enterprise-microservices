package com.enterprise.userservice.controller;

import com.enterprise.userservice.dto.ApiResponseDto;
import com.enterprise.userservice.dto.UserRequestDto;
import com.enterprise.userservice.dto.UserResponseDto;
import com.enterprise.userservice.service.UserService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * UserController — REST API endpoint definitions
 */
@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private static final Logger log = LoggerFactory.getLogger(UserController.class);
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<ApiResponseDto<UserResponseDto>> createUser(
            @Valid @RequestBody UserRequestDto requestDto
    ) {
        log.info("POST /api/v1/users - Creating user: {}", requestDto.getEmail());

        UserResponseDto createdUser = userService.createUser(requestDto);

        return ResponseEntity
                .status(HttpStatus.CREATED)  // 201
                .body(ApiResponseDto.success("User registered successfully", createdUser));
    }

    @GetMapping("/{userId}")
    public ResponseEntity<ApiResponseDto<UserResponseDto>> getUserById(
            @PathVariable UUID userId
    ) {
        log.info("GET /api/v1/users/{}", userId);

        UserResponseDto user = userService.getUserById(userId);

        return ResponseEntity.ok(
                ApiResponseDto.success("User retrieved successfully", user)
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponseDto<List<UserResponseDto>>> getUsers(
            @RequestParam(required = false) String email,
            @RequestParam(required = false) String search
    ) {
        if (email != null && !email.isBlank()) {
            log.info("GET /api/v1/users?email={}", email);
            UserResponseDto user = userService.getUserByEmail(email);
            return ResponseEntity.ok(
                    ApiResponseDto.success("User retrieved successfully", List.of(user))
            );
        }

        if (search != null && !search.isBlank()) {
            log.info("GET /api/v1/users?search={}", search);
            List<UserResponseDto> users = userService.searchUsers(search);
            return ResponseEntity.ok(
                    ApiResponseDto.success(users.size() + " user(s) found", users)
            );
        }

        log.info("GET /api/v1/users - Fetching all users");
        List<UserResponseDto> users = userService.getAllUsers();

        return ResponseEntity.ok(
                ApiResponseDto.success("Users retrieved successfully", users)
        );
    }

    @PutMapping("/{userId}")
    public ResponseEntity<ApiResponseDto<UserResponseDto>> updateUser(
            @PathVariable UUID userId,
            @Valid @RequestBody UserRequestDto requestDto
    ) {
        log.info("PUT /api/v1/users/{}", userId);

        UserResponseDto updatedUser = userService.updateUser(userId, requestDto);

        return ResponseEntity.ok(
                ApiResponseDto.success("User updated successfully", updatedUser)
        );
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<ApiResponseDto<Void>> deleteUser(
            @PathVariable UUID userId
    ) {
        log.info("DELETE /api/v1/users/{}", userId);

        userService.deleteUser(userId);

        return ResponseEntity.ok(
                ApiResponseDto.success("User deleted successfully")
        );
    }
}

