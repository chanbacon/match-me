package kood.matchme.backend.feature.common.exceptions;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import kood.matchme.backend.feature.common.ErrorResponse;
import tools.jackson.databind.exc.MismatchedInputException;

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
    var body = ex.getMessage();

    // Lombok @NonNull handler
    if (ex.getMessage().contains("is marked non-null but is null")) {
      String fieldName = ex.getMessage().split("problem: ")[1].split(" ")[0];
      body = fieldName + " must not be null";

    } else if (ex.getCause() instanceof MismatchedInputException mismatched) {
      var property = mismatched.getPath().getLast().getPropertyName();
      body = String.format("Property '%s' has invalid value", property);
    }

    return ResponseEntity
        .status(HttpStatus.BAD_REQUEST)
        .body(ErrorResponse.asString(body));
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
        .body(ErrorResponse.asString(ex.getMessage()));
  }

  @ExceptionHandler(NoPermissions.class)
  public ResponseEntity<String> handleNoPermissions(NoPermissions ex) {
    return ResponseEntity
        .status(HttpStatus.FORBIDDEN)
        .body(ErrorResponse.asString(ex.getMessage()));
  }

}
