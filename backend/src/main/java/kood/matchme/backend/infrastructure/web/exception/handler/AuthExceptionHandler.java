package kood.matchme.backend.infrastructure.web.exception.handler;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import kood.matchme.backend.domain.exception.Unauthorized;
import kood.matchme.backend.infrastructure.web.exception.ErrorResponse;

@RestControllerAdvice
public class AuthExceptionHandler {

  @ExceptionHandler(AccessDeniedException.class)
  public ResponseEntity<String> handleAuthorizationDenied(AccessDeniedException ex) {
    return ResponseEntity
        // shadow 403 with 404 per requirement
        .status(HttpStatus.NOT_FOUND)
        .body(ErrorResponse.fromString("User not found"));
  }

  @ExceptionHandler(Unauthorized.class)
  public ResponseEntity<String> handleUnauthorized(Unauthorized ex) {
    return ResponseEntity
        .status(HttpStatus.UNAUTHORIZED)
        .body(ErrorResponse.fromString("Unauthorized"));
  }

}
