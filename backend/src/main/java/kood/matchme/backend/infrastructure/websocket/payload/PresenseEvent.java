package kood.matchme.backend.infrastructure.websocket.payload;

import java.util.List;

public record PresenseEvent(
    List<String> userIds,
    String status) {

  public static PresenseEvent online(List<String> userIds) {
    return new PresenseEvent(userIds, "ONLINE_USERS");
  }

  public static PresenseEvent offline(List<String> userIds) {
    return new PresenseEvent(userIds, "OFFLINE_USERS");
  }
}
