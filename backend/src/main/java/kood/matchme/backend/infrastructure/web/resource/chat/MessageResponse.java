package kood.matchme.backend.infrastructure.web.resource.chat;

public record MessageResponse(
    String id,
    String content,
    String senderId,
    String chatId,
    String createdAt,
    String readAt) {
}
