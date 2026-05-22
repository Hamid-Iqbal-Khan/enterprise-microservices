package com.enterprise.userservice.exception;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * ErrorResponseDto — Standardized error response structure
 */
public class ErrorResponseDto {

    private boolean success = false;
    private int status;
    private String error;
    private String message;
    private String path;
    private LocalDateTime timestamp;
    private Map<String, String> validationErrors; // only for 400 responses

    public ErrorResponseDto() {}

    public ErrorResponseDto(boolean success, int status, String error, String message, String path, LocalDateTime timestamp, Map<String, String> validationErrors) {
        this.success = success;
        this.status = status;
        this.error = error;
        this.message = message;
        this.path = path;
        this.timestamp = timestamp;
        this.validationErrors = validationErrors;
    }

    public boolean isSuccess() {
        return success;
    }

    public void setSuccess(boolean success) {
        this.success = success;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getError() {
        return error;
    }

    public void setError(String error) {
        this.error = error;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public String getPath() {
        return path;
    }

    public void setPath(String path) {
        this.path = path;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public Map<String, String> getValidationErrors() {
        return validationErrors;
    }

    public void setValidationErrors(Map<String, String> validationErrors) {
        this.validationErrors = validationErrors;
    }

    public static ErrorResponseDtoBuilder builder() {
        return new ErrorResponseDtoBuilder();
    }

    public static class ErrorResponseDtoBuilder {
        private boolean success = false;
        private int status;
        private String error;
        private String message;
        private String path;
        private LocalDateTime timestamp;
        private Map<String, String> validationErrors;

        public ErrorResponseDtoBuilder success(boolean success) {
            this.success = success;
            return this;
        }
        public ErrorResponseDtoBuilder status(int status) {
            this.status = status;
            return this;
        }
        public ErrorResponseDtoBuilder error(String error) {
            this.error = error;
            return this;
        }
        public ErrorResponseDtoBuilder message(String message) {
            this.message = message;
            return this;
        }
        public ErrorResponseDtoBuilder path(String path) {
            this.path = path;
            return this;
        }
        public ErrorResponseDtoBuilder timestamp(LocalDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }
        public ErrorResponseDtoBuilder validationErrors(Map<String, String> validationErrors) {
            this.validationErrors = validationErrors;
            return this;
        }
        public ErrorResponseDto build() {
            return new ErrorResponseDto(success, status, error, message, path, timestamp, validationErrors);
        }
    }
}
