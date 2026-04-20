package kood.matchme.backend.infrastructure.websocket.payload;

public record TypingRequest(
    String chatId,
    boolean isTyping) {
}
