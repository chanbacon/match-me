package kood.matchme.backend.feature.auth.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import lombok.extern.slf4j.Slf4j;

import kood.matchme.backend.feature.common.ErrorResponse;

@Slf4j
@RestControllerAdvice
public class AuthExceptionHandlerController {

  @ExceptionHandler(InvalidCredentialsException.class)
  public ResponseEntity<String> handleInvalidCredentials(InvalidCredentialsException ex) {
    return ResponseEntity
        .status(HttpStatus.UNAUTHORIZED)
        .body(ErrorResponse.asString("Invalid email or password"));
  }

  @ExceptionHandler(AccessDeniedException.class)
  public ResponseEntity<String> handleAuthorizationDenied(AccessDeniedException ex) {
    return ResponseEntity
        // shadow 403 with 404 per requirement
        .status(HttpStatus.NOT_FOUND)
        .build();
  }

}
