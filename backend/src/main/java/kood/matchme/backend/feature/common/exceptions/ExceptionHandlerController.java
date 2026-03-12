package kood.matchme.backend.feature.common.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import kood.matchme.backend.feature.common.ErrorResponse;

@RestControllerAdvice
public class ExceptionHandlerController {

  @ExceptionHandler(ResourceNotFound.class)
  public ResponseEntity<String> handleResourceNotFound(ResourceNotFound ex) {
    return ResponseEntity
        .status(HttpStatus.NOT_FOUND)
        .body(ErrorResponse.asString(ex.getMessage()));
  }

  @ExceptionHandler(ResourceAlreadyExists.class)
  public ResponseEntity<String> handleResourceAlreadyExists(ResourceAlreadyExists ex) {
    return ResponseEntity
        .status(HttpStatus.CONFLICT)
        .body(ErrorResponse.asString(ex.getMessage()));
  }

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<String> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
    return ResponseEntity
        .status(HttpStatus.BAD_REQUEST)
        .body(ErrorResponse.asString(ex.getMessage()));
  }

  @ExceptionHandler(InvalidPropertyValue.class)
  public ResponseEntity<String> handleInvalidPropertyValue(InvalidPropertyValue ex) {
    return ResponseEntity
      .status(HttpStatus.BAD_REQUEST)
      .body(ErrorResponse.asString(ex.getMessage()));
  }

}
