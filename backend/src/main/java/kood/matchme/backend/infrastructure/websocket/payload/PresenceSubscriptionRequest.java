package kood.matchme.backend.infrastructure.websocket.payload;

import java.util.List;

public record PresenceSubscriptionRequest(
    List<String> userIds) {
}
