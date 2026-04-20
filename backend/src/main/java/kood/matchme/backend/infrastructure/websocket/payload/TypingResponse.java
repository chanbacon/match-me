package kood.matchme.backend.infrastructure.websocket.payload;

public record TypingResponse(
    String chatId,
    String userId,
    boolean isTyping) {
}
