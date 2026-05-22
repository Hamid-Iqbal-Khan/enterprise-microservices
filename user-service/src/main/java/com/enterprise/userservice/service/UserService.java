package com.enterprise.userservice.service;

import com.enterprise.userservice.dto.UserRequestDto;
import com.enterprise.userservice.dto.UserResponseDto;
import java.util.List;
import java.util.UUID;

/**
 * UserService — Service interface
 *
 * WHY interface + implementation separation?
 *
 * 1. SOLID - Dependency Inversion Principle (DIP):
 *    Controller depends on abstraction (interface),
 *    not on concrete implementation.
 *    Tomorrow you can swap UserServiceImpl with
 *    UserServiceV2Impl without changing the controller.
 *
 * 2. Testability:
 *    In unit tests, you mock the interface, not the class.
 *    Mockito.mock(UserService.class) is clean and easy.
 *
 * 3. Spring AOP (Aspect-Oriented Programming):
 *    @Transactional works via proxying — Spring creates a
 *    proxy that wraps your implementation. Interface-based
 *    proxying is cleaner and more reliable.
 *
 * 4. Documents the contract:
 *    The interface IS the documentation.
 *    Anyone reading it knows WHAT the service does without
 *    reading implementation details.
 */
public interface UserService {

    UserResponseDto createUser(UserRequestDto requestDto);

    UserResponseDto getUserById(UUID userId);

    UserResponseDto getUserByEmail(String email);

    List<UserResponseDto> getAllUsers();

    UserResponseDto updateUser(UUID userId, UserRequestDto requestDto);

    void deleteUser(UUID userId);

    List<UserResponseDto> searchUsers(String searchTerm);
}
