package kood.matchme.backend.infrastructure.websocket.payload;

public enum PresenceStatus {
  ONLINE, OFFLINE;

  @Override
  public String toString() {
    return switch (this) {
      case ONLINE -> "USER_ONLINE";
      case OFFLINE -> "USER_OFFLINE";
    };
  }
}
