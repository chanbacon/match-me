package kood.matchme.backend.domain.exception;

public class AccessDenied extends RuntimeException {
  public AccessDenied() {
    super("Access denied");
  }
}
