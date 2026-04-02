package kood.matchme.backend.infrastructure.web.exception.handler;

import java.io.FileNotFoundException;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import tools.jackson.databind.exc.MismatchedInputException;

import kood.matchme.backend.infrastructure.web.exception.ErrorResponse;
import kood.matchme.backend.infrastructure.web.exception.InvalidPropertyValue;

@RestControllerAdvice
public class GlobalExceptionHandler {

  @ExceptionHandler(HttpMessageNotReadableException.class)
  public ResponseEntity<String> handleHttpMessageNotReadable(HttpMessageNotReadableException ex) {
    var body = switch (ex.getMostSpecificCause()) {
      case MismatchedInputException mie -> {
        var property = mie.getPath().getLast().getPropertyName();
        yield String.format("Property '%s' has invalid value", property);
      }
      case InvalidPropertyValue ipv ->
        ipv.getMessage();
      default ->
        ex.getMessage();
    };

    return ResponseEntity
        .status(HttpStatus.BAD_REQUEST)
        .body(ErrorResponse.fromString(body));
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  public ResponseEntity<Map<String, String>> handleMethodArgumentNotValid(MethodArgumentNotValidException ex) {
    var errors = new HashMap<String, String>();

    ex.getBindingResult().getAllErrors().forEach(error -> {
      var field = ((FieldError) error).getField();
      var message = error.getDefaultMessage();

      errors.put("error", field + " " + message);
    });

    return ResponseEntity
        .status(HttpStatus.BAD_REQUEST)
        .body(errors);
  }

  @ExceptionHandler(InvalidPropertyValue.class)
  public ResponseEntity<String> handleInvalidPropertyValue(InvalidPropertyValue ex) {
    return ResponseEntity
        .status(HttpStatus.BAD_REQUEST)
        .body(ErrorResponse.fromString(ex.getMessage()));
  }

  @ExceptionHandler(UnsupportedOperationException.class)
  public ResponseEntity<String> handleUnsupportedOperation(UnsupportedOperationException ex) {
    return ResponseEntity
        .status(HttpStatus.NOT_IMPLEMENTED)
        .body(ErrorResponse.fromString(ex.getMessage()));
  }

  @ExceptionHandler(FileNotFoundException.class)
  public ResponseEntity<String> handleFileNotFound(FileNotFoundException ex) {
    var message = ex.getMessage().startsWith("images/")
        ? "Image not found"
        : ex.getMessage();
    return ResponseEntity
        .status(HttpStatus.NOT_FOUND)
        .body(ErrorResponse.fromString(message));
  }
  
}
