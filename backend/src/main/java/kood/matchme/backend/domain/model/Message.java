package kood.matchme.backend.domain.model;

import java.time.Instant;
import java.util.Optional;

import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.valueobject.MessageContent;

public record Message(
    Id<Message> id,
    Id<Chat> chatId,
    Id<User> senderId,
    MessageContent content,
    Instant createdAt,
    Optional<Instant> readAt) {
}
