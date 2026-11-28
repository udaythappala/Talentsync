package com.talentsync.auth.exception;

import org.springframework.web.bind.annotation.*;
import org.springframework.http.*;
import jakarta.servlet.http.HttpServletRequest;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private ResponseEntity<ApiError> error(
            int status,
            String message,
            HttpServletRequest req) {

        return ResponseEntity.status(status)
                .body(ApiError.of(status, message, req));
    }

    @ExceptionHandler({
            DuplicateResourceException.class,
            DataIntegrityViolationException.class
    })
    public ResponseEntity<ApiError> conflict(
            Exception e,
            HttpServletRequest req) {

        return error(
                409,
                "Email already registered or constraint conflict",
                req);
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ApiError> unauthorized(
            Exception e,
            HttpServletRequest req) {

        return error(401, "Invalid credentials", req);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiError> forbidden(
            AccessDeniedException e,
            HttpServletRequest req) {

        return error(403, "Access denied", req);
    }

    @ExceptionHandler(InvalidRegistrationException.class)
    public ResponseEntity<ApiError> registration(
            InvalidRegistrationException e,
            HttpServletRequest req) {

        return error(400, e.getMessage(), req);
    }

    @ExceptionHandler({
            MethodArgumentNotValidException.class,
            HttpMessageNotReadableException.class,
            MethodArgumentTypeMismatchException.class
    })
    public ResponseEntity<ApiError> invalid(
            Exception e,
            HttpServletRequest req) {

        return error(400, "Invalid request fields", req);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiError> responseStatus(
            ResponseStatusException e,
            HttpServletRequest req) {

        return error(
                e.getStatusCode().value(),
                e.getReason(),
                req);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> unexpected(
            Exception e,
            HttpServletRequest req) {

        return error(500, "Internal server error", req);
    }
}