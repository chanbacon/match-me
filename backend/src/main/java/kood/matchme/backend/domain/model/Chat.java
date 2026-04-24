package kood.matchme.backend.domain.model;

import java.time.Instant;
import java.util.List;

import kood.matchme.backend.domain.model.valueobject.Id;

public record Chat(
    Id<Chat> id,
    List<Id<User>> participantIds,
    List<Id<Message>> messageIds,
    Instant createdAt,
    List<Id<User>> hasUnread) {
}
