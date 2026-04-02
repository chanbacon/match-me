package kood.matchme.backend.domain.model;

import java.time.Instant;

import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.valueobject.MessageContent;

public record Message(
    Id<Message> id,
    Id<Chat> chatId,
    Id<User> senderId,
    MessageContent content,
    Instant createdAt,
    Instant readAt) {
}
