package kood.matchme.backend.infrastructure.websocket.payload;

/**
 * Payload pushed to {@code /user/queue/messages} for every participant of a chat.
 * The frontend uses {@code clientMessageId} to reconcile optimistic messages.
 */
public record MessageResponse(
    String id,
    String chatId,
    String senderId,
    String content,
    String createdAt,
    String readAt,
    String clientMessageId) {
}
