package kood.matchme.backend.infrastructure.web.resource.chat;

import java.util.List;

public record ChatResponse(
    String id,
    List<String> participantIds,
    List<MessageResponse> messages,
    String createdAt,
    Boolean hasUnread) {
}
