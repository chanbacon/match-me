package kood.matchme.backend.feature.user.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import kood.matchme.backend.feature.common.ErrorResponse;

@RestControllerAdvice
public class UserExceptionHandlerController {

  @ExceptionHandler(EmailTakenException.class)
  public ResponseEntity<String> handleEmailTaken(EmailTakenException ex) {
    return ResponseEntity
        .status(HttpStatus.CONFLICT)
        .body(ErrorResponse.asString("This email is already registered"));
  }

}
