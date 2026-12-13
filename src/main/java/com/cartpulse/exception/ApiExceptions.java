package com.cartpulse.exception;
public final class ApiExceptions {
    private ApiExceptions() {}
    public static class ResourceNotFoundException extends RuntimeException {
        public ResourceNotFoundException(String message) { super(message); }
    }
    public static class BadRequestException extends RuntimeException {
        public BadRequestException(String message) { super(message); }
    }
    public static class ConflictException extends RuntimeException {
        public ConflictException(String message) { super(message); }
    }
    public static class ForbiddenActionException extends RuntimeException {
        public ForbiddenActionException(String message) { super(message); }
    }
}
