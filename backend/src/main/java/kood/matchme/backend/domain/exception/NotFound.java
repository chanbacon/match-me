package kood.matchme.backend.domain.exception;

import lombok.Getter;

@Getter
public class NotFound extends RuntimeException {

  private final String resourceName;

  public NotFound(String resourceName) {
    super(resourceName);
    this.resourceName = resourceName;
  }

  public NotFound(Class<?> clazz) {
    this(clazz.getSimpleName());
  }

}
