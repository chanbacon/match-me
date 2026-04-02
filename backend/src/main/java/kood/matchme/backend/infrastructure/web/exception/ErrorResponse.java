package kood.matchme.backend.infrastructure.web.exception;

public record ErrorResponse(
    String error) {

  @Override
  public String toString() {
    return fromString(error);
  }

  public static String fromString(String message) {
    return "{ \"error\": \"" + message + "\" }";
  }
}
