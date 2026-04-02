package kood.matchme.backend.domain.model;

import java.time.Instant;
import java.util.Optional;

import kood.matchme.backend.domain.model.valueobject.Email;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.valueobject.Update;

public record Account(
    Id<Account> id,
    Email email,
    String passwordHash,
    Instant createdAt,
    Optional<Instant> deletedAt,

    Id<User> userId) {

  public record Partial(
      Optional<Email> email,
      Optional<String> passwordHash) implements Update<Account> {
  }
}
