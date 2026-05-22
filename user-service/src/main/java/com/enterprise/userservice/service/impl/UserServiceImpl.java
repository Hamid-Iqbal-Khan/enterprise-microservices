package com.enterprise.userservice.service.impl;

import com.enterprise.userservice.dto.UserRequestDto;
import com.enterprise.userservice.dto.UserResponseDto;
import com.enterprise.userservice.entity.User;
import com.enterprise.userservice.entity.UserStatus;
import com.enterprise.userservice.exception.UserAlreadyExistsException;
import com.enterprise.userservice.exception.UserNotFoundException;
import com.enterprise.userservice.repository.UserRepository;
import com.enterprise.userservice.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * UserServiceImpl — Business logic implementation
 */
@Service
@Transactional(readOnly = true)
public class UserServiceImpl implements UserService {

    private static final Logger log = LoggerFactory.getLogger(UserServiceImpl.class);
    private final UserRepository userRepository;

    public UserServiceImpl(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Create User — Write operation
     *
     * @Transactional: Overrides class-level readOnly=true
     * WHY transactional? If save fails midway (e.g., DB constraint violation),
     * the entire operation rolls back atomically.
     *
     * Business Rules Enforced:
     * 1. No duplicate email
     * 2. No duplicate phone number
     * 3. Map DTO → Entity → Save → Map Entity → DTO
     *
     * Notice: We never expose the entity outside this layer
     */
    @Override
    @Transactional
    public UserResponseDto createUser(UserRequestDto requestDto) {
        log.info("Creating new user with email: {}", requestDto.getEmail());

        // Rule 1: Check email uniqueness BEFORE attempting DB insert
        // WHY? Cleaner error message than DataIntegrityViolationException
        if (userRepository.existsByEmail(requestDto.getEmail())) {
            log.warn("Attempt to register duplicate email: {}", requestDto.getEmail());
            throw new UserAlreadyExistsException("email", requestDto.getEmail());
        }

        // Rule 2: Check phone uniqueness (if phone provided)
        if (requestDto.getPhoneNumber() != null &&
                userRepository.existsByPhoneNumber(requestDto.getPhoneNumber())) {
            throw new UserAlreadyExistsException("phone number", requestDto.getPhoneNumber());
        }

        // Map DTO → Entity using Builder pattern
        // WHY not pass DTO directly to repository?
        // Repository works with entities (JPA concern)
        // Service works with DTOs (business concern)
        // Separation keeps layers clean
        User user = User.builder()
                .firstName(requestDto.getFirstName().trim())
                .lastName(requestDto.getLastName().trim())
                .email(requestDto.getEmail().toLowerCase()) // Normalize email to lowercase
                .password(requestDto.getPassword())         // TODO: BCrypt hash this (Spring Security phase)
                .phoneNumber(requestDto.getPhoneNumber())
                .status(UserStatus.ACTIVE)
                .build();

        User savedUser = userRepository.save(user);

        log.info("User created successfully with ID: {}", savedUser.getId());

        // Map Entity → Response DTO
        return mapToResponseDto(savedUser);
    }

    @Override
    public UserResponseDto getUserById(UUID userId) {
        log.debug("Fetching user by ID: {}", userId);

        // orElseThrow: If not found, throw our custom exception
        // This is the idiomatic Optional handling pattern
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        return mapToResponseDto(user);
    }

    @Override
    public UserResponseDto getUserByEmail(String email) {
        log.debug("Fetching user by email: {}", email);

        User user = userRepository.findByEmail(email.toLowerCase())
                .orElseThrow(() -> new UserNotFoundException(email));

        return mapToResponseDto(user);
    }

    @Override
    public List<UserResponseDto> getAllUsers() {
        log.debug("Fetching all active users");

        return userRepository.findByStatus(UserStatus.ACTIVE)
                .stream()
                .map(this::mapToResponseDto)
                // Java Streams — functional, clean, efficient
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public UserResponseDto updateUser(UUID userId, UserRequestDto requestDto) {
        log.info("Updating user with ID: {}", userId);

        User existingUser = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        // Check if email is being changed and if new email is already taken
        if (!existingUser.getEmail().equals(requestDto.getEmail().toLowerCase()) &&
                userRepository.existsByEmail(requestDto.getEmail())) {
            throw new UserAlreadyExistsException("email", requestDto.getEmail());
        }

        // Update fields — using setters on the managed entity
        // WHY no explicit save()?
        // JPA dirty checking: Hibernate tracks changes to managed entities.
        // At transaction commit, it automatically generates UPDATE SQL.
        // save() would work too, but it's redundant here.
        existingUser.setFirstName(requestDto.getFirstName().trim());
        existingUser.setLastName(requestDto.getLastName().trim());
        existingUser.setEmail(requestDto.getEmail().toLowerCase());
        existingUser.setPhoneNumber(requestDto.getPhoneNumber());
        
        // Add password update logic
        if (requestDto.getPassword() != null && !requestDto.getPassword().trim().isEmpty()) {
            // TODO: BCrypt hash this (Spring Security phase)
            existingUser.setPassword(requestDto.getPassword());
        }

        log.info("User updated successfully: {}", userId);

        return mapToResponseDto(existingUser);
    }

    @Override
    @Transactional
    public void deleteUser(UUID userId) {
        log.info("Soft-deleting user with ID: {}", userId);

        if (!userRepository.existsById(userId)) {
            throw new UserNotFoundException(userId);
        }

        // SOFT DELETE — set status to DELETED, don't remove the row
        int updatedRows = userRepository.updateUserStatus(userId, UserStatus.DELETED);

        if (updatedRows == 0) {
            log.error("Failed to soft-delete user: {}", userId);
            throw new RuntimeException("Failed to delete user");
        }

        log.info("User soft-deleted successfully: {}", userId);
    }

    @Override
    public List<UserResponseDto> searchUsers(String searchTerm) {
        log.debug("Searching users with term: {}", searchTerm);

        return userRepository.searchUsers(searchTerm)
                .stream()
                .filter(user -> user.getStatus() != UserStatus.DELETED)
                .map(this::mapToResponseDto)
                .collect(Collectors.toList());
    }

    /**
     * Private mapping method — Entity to Response DTO
     *
     * WHY a private method instead of a Mapper class?
     * For now, this is sufficient. In a later module,
     * we'll replace this with MapStruct — generates
     * mapping code at compile time, zero reflection overhead.
     *
     * The Record's compact constructor is called here.
     */
    private UserResponseDto mapToResponseDto(User user) {
        return new UserResponseDto(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getStatus(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
