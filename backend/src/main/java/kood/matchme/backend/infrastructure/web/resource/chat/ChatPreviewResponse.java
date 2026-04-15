package kood.matchme.backend.infrastructure.web.resource.chat;

public record ChatPreviewResponse(
    String id,
    String otherUserId,
    String lastMessage,
    String lastMessageAt,
    Boolean hasUnread) {
}
