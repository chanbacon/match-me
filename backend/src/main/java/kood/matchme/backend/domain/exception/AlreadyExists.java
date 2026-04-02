package kood.matchme.backend.domain.exception;

import lombok.Getter;

@Getter
public class AlreadyExists extends RuntimeException {

  private final String resourceName;

  public AlreadyExists(String resourceName) {
    super(resourceName);
    this.resourceName = resourceName;
  }

  public AlreadyExists(Class<?> clazz) {
    this(clazz.getSimpleName());
  }

}
