package com.enterprise.userservice.dto;

import jakarta.validation.constraints.*;

/**
 * UserRequestDto — Incoming payload for user creation/update
 *
 * KEY PRINCIPLE: This is NOT your entity. It's your API contract.
 * The client sees this structure. Your DB schema is hidden.
 */
public class UserRequestDto {

    @NotBlank(message = "First name is required")
    @Size(min = 2, max = 100, message = "First name must be between 2 and 100 characters")
    @Pattern(regexp = "^[a-zA-Z\\s-']+$", message = "First name contains invalid characters")
    private String firstName;

    @NotBlank(message = "Last name is required")
    @Size(min = 2, max = 100, message = "Last name must be between 2 and 100 characters")
    private String lastName;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email address")
    @Size(max = 255, message = "Email must not exceed 255 characters")
    private String email;

    @NotBlank(message = "Password is required")
    @Size(min = 8, max = 64, message = "Password must be between 8 and 64 characters")
    // Pattern: at least 1 uppercase, 1 lowercase, 1 digit, 1 special char
    @Pattern(
            regexp = "^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[@#$%^&+=!]).*$",
            message = "Password must contain at least one digit, one lowercase, one uppercase, and one special character"
    )
    private String password;

    @Pattern(regexp = "^[+]?[0-9]{10,15}$", message = "Invalid phone number format")
    private String phoneNumber;

    public UserRequestDto() {}

    public UserRequestDto(String firstName, String lastName, String email, String password, String phoneNumber) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.phoneNumber = phoneNumber;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    @Override
    public String toString() {
        return "UserRequestDto{" +
                "firstName='" + firstName + '\'' +
                ", lastName='" + lastName + '\'' +
                ", email='" + email + '\'' +
                ", phoneNumber='" + phoneNumber + '\'' +
                '}';
    }

    public static UserRequestDtoBuilder builder() {
        return new UserRequestDtoBuilder();
    }

    public static class UserRequestDtoBuilder {
        private String firstName;
        private String lastName;
        private String email;
        private String password;
        private String phoneNumber;

        public UserRequestDtoBuilder firstName(String firstName) {
            this.firstName = firstName;
            return this;
        }
        public UserRequestDtoBuilder lastName(String lastName) {
            this.lastName = lastName;
            return this;
        }
        public UserRequestDtoBuilder email(String email) {
            this.email = email;
            return this;
        }
        public UserRequestDtoBuilder password(String password) {
            this.password = password;
            return this;
        }
        public UserRequestDtoBuilder phoneNumber(String phoneNumber) {
            this.phoneNumber = phoneNumber;
            return this;
        }
        public UserRequestDto build() {
            return new UserRequestDto(firstName, lastName, email, password, phoneNumber);
        }
    }
}
