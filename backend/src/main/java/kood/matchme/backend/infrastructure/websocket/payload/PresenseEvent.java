package kood.matchme.backend.infrastructure.websocket.payload;

public record PresenseEvent(
    String userId,
    String status) {

  public static PresenseEvent online(String userId) {
    return new PresenseEvent(userId, "USER_ONLINE");
  }

  public static PresenseEvent offline(String userId) {
    return new PresenseEvent(userId, "USER_OFFLINE");
  }
}
