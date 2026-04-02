package kood.matchme.backend.domain.model;

import java.net.URI;
import java.util.List;
import java.util.Optional;

import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.valueobject.Update;

public record User(
    Id<User> id,
    String name,
    URI profilePictureUri,

    Id<Account> accountId,
    Optional<Id<Bio>> bioId,
    Optional<Id<Profile>> profileId,
    Optional<Id<Preference>> preferenceId,
    List<Id<Connection>> connections) {

  public record Partial(
      Optional<String> name,
      Optional<URI> profilePictureUri) implements Update<User> {
  }
}
