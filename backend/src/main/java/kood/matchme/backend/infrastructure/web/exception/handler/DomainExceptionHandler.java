package kood.matchme.backend.infrastructure.web.exception.handler;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import kood.matchme.backend.domain.exception.AccessDenied;
import kood.matchme.backend.domain.exception.AlreadyExists;
import kood.matchme.backend.domain.exception.EmailTaken;
import kood.matchme.backend.domain.exception.InvalidCredentials;
import kood.matchme.backend.domain.exception.NotFound;
import kood.matchme.backend.infrastructure.web.exception.ErrorResponse;

@RestControllerAdvice
public class DomainExceptionHandler {

  @ExceptionHandler(EmailTaken.class)
  public ResponseEntity<String> handleEmailTaken(EmailTaken ex) {
    return ResponseEntity
        .status(HttpStatus.CONFLICT)
        .body(ErrorResponse.fromString("This email is already registered"));
  }

  @ExceptionHandler(NotFound.class)
  public ResponseEntity<String> handleResourceNotFound(NotFound ex) {
    return ResponseEntity
        .status(HttpStatus.NOT_FOUND)
        .body(ErrorResponse.fromString(ex.getMessage() + " not found"));
  }

  @ExceptionHandler(AlreadyExists.class)
  public ResponseEntity<String> handleResourceAlreadyExists(AlreadyExists ex) {
    return ResponseEntity
        .status(HttpStatus.CONFLICT)
        .body(ErrorResponse.fromString(ex.getMessage() + " already exists"));
  }

  @ExceptionHandler(AccessDenied.class)
  public ResponseEntity<String> handleAccessDenied(AccessDenied ex) {
    return ResponseEntity
        .status(HttpStatus.FORBIDDEN)
        .body(ErrorResponse.fromString(ex.getMessage()));
  }

  @ExceptionHandler(InvalidCredentials.class)
  public ResponseEntity<String> handleInvalidCredentials(InvalidCredentials ex) {
    return ResponseEntity
        .status(HttpStatus.UNAUTHORIZED)
        .body(ErrorResponse.fromString("Invalid email or password"));
  }

}
