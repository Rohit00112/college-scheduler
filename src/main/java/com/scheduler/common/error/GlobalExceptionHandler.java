package com.scheduler.common.error;

import com.scheduler.timetable.error.SchedulingConflictException;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.ConstraintViolationException;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.NoHandlerFoundException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {
  private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ProblemDetail validation(MethodArgumentNotValidException e) {
    var errors =
        e.getBindingResult().getFieldErrors().stream()
            .map(fe -> new ApiError(fe.getField(), fe.getDefaultMessage()))
            .toList();
    return ProblemDetailFactory.of(
        HttpStatus.BAD_REQUEST, "validation_failed", "Validation Failed", errors);
  }

  @ExceptionHandler(ConstraintViolationException.class)
  public ProblemDetail constraint(ConstraintViolationException e) {
    var errors =
        e.getConstraintViolations().stream()
            .map(v -> new ApiError(v.getPropertyPath().toString(), v.getMessage()))
            .toList();
    return ProblemDetailFactory.of(
        HttpStatus.BAD_REQUEST, "validation_failed", "Validation Failed", errors);
  }

  @ExceptionHandler(BadCredentialsException.class)
  public ProblemDetail badCreds(BadCredentialsException e) {
    return ProblemDetailFactory.of(
        HttpStatus.UNAUTHORIZED, "invalid_credentials", "Invalid Credentials");
  }

  @ExceptionHandler(AccessDeniedException.class)
  public ProblemDetail forbidden(AccessDeniedException e) {
    return ProblemDetailFactory.of(HttpStatus.FORBIDDEN, "forbidden", "Forbidden");
  }

  @ExceptionHandler({
    EntityNotFoundException.class,
    NoHandlerFoundException.class,
    NoResourceFoundException.class
  })
  public ProblemDetail notFound(Exception e) {
    return ProblemDetailFactory.of(HttpStatus.NOT_FOUND, "not_found", "Not Found");
  }

  @ExceptionHandler(DataIntegrityViolationException.class)
  public ProblemDetail conflict(DataIntegrityViolationException e) {
    return ProblemDetailFactory.of(HttpStatus.CONFLICT, "conflict", "Conflict");
  }
  
  @ExceptionHandler(SchedulingConflictException.class)
  public ProblemDetail schedulingConflict(SchedulingConflictException e) {
    var error = new ApiError("timeslot", e.getMessage());
    return ProblemDetailFactory.of(
        HttpStatus.BAD_REQUEST, "scheduling_conflict", "Scheduling Conflict", List.of(error));
  }

  @ExceptionHandler(IllegalArgumentException.class)
  public ProblemDetail badRequest(IllegalArgumentException e) {
    return ProblemDetailFactory.of(
        HttpStatus.BAD_REQUEST, "bad_request", e.getMessage(), List.of());
  }

  @ExceptionHandler(Exception.class)
  public ProblemDetail fallback(Exception e) {
    log.error("Unhandled exception occurred", e);
    return ProblemDetailFactory.of(
        HttpStatus.INTERNAL_SERVER_ERROR, "internal_error", "Internal Server Error");
  }
}
