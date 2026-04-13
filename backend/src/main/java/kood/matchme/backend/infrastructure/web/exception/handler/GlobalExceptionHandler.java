package kood.matchme.backend.infrastructure.web.exception.handler;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.server.UnsupportedMediaTypeStatusException;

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

  @ExceptionHandler(UnsupportedMediaTypeStatusException.class)
  public ResponseEntity<Map<String, Object>> handleUnsupportedMediaTypeStatus(UnsupportedMediaTypeStatusException ex) {
    var message = Map.<String, Object>of(
        "error", "Media type is not supported",
        "provided", ex.getContentType().toString(),
        "supported", ex.getSupportedMediaTypes().parallelStream()
            .map(MediaType::toString)
            .toList());

    return ResponseEntity
        .status(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
        .body(message);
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

}
