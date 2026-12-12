package com.forgottensprint.project_scholar_enrollment_service.exception;

import com.forgottensprint.project_scholar_enrollment_service.dto.EnrollmentErrorResponse;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.converter.HttpMessageNotReadableException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(DuplicateEnrollmentException.class)
    public ResponseEntity<EnrollmentErrorResponse> handleDuplicate(
            DuplicateEnrollmentException ex) {

        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new EnrollmentErrorResponse(
                        "ALREADY_ENROLLED",
                        ex.getMessage()
                ));
    }

    @ExceptionHandler(EnrollmentNotFoundException.class)
    public ResponseEntity<EnrollmentErrorResponse> handleNotFound(
            EnrollmentNotFoundException ex) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new EnrollmentErrorResponse(
                        "ENROLLMENT_NOT_FOUND",
                        ex.getMessage()
                ));
    }

    @ExceptionHandler(InvalidEnrollmentException.class)
    public ResponseEntity<EnrollmentErrorResponse> handleInvalid(
            InvalidEnrollmentException ex) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new EnrollmentErrorResponse(
                        "INVALID_ENROLLMENT",
                        ex.getMessage()
                ));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<EnrollmentErrorResponse> handleValidation(
            MethodArgumentNotValidException ex) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new EnrollmentErrorResponse(
                        "INVALID_ENROLLMENT",
                        "Invalid enrollment information provided."
                ));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<EnrollmentErrorResponse> handleUnreadable(
            HttpMessageNotReadableException ex) {

        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(new EnrollmentErrorResponse(
                        "INVALID_STATUS",
                        "Invalid request body or enrollment status."
                ));
    }
}