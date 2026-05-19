package kood.matchme.backend.domain.model;

import java.time.Instant;
import java.util.Optional;

import kood.matchme.backend.domain.model.enums.*;
import kood.matchme.backend.domain.model.valueobject.Id;

public record Connection(
    Id<Connection> id,
    Id<User> initiatorId,
    Id<User> receiverId,
    ConnectionStatus status,
    Instant initiatedAt,
    Optional<Instant> acceptedAt,
    Optional<Instant> rejectedAt) {

  public record New(
      Id<User> receiverId) {
  }

  public record Partial(
      Optional<ConnectionStatus> status) {
  }
}
