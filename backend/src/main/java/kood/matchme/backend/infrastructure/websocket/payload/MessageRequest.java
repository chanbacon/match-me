package kood.matchme.backend.infrastructure.websocket.payload;

public record MessageRequest(
    String chatId,
    String content,
    String clientMessageId) {
}
