package kood.matchme.backend.infrastructure.websocket.payload;

public record PresenseEvent(
    String userId,
    String status) {

  public static PresenseEvent of(String userId, PresenceStatus status) {
    return new PresenseEvent(userId, status.toString());
  }
}
