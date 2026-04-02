package kood.matchme.backend.infrastructure.web.exception;

import lombok.*;

@Getter
public class InvalidPropertyValue extends RuntimeException {

  private final String message;

  public InvalidPropertyValue(String message) {
    super(message);
    this.message = message;
  }

}
