package kood.matchme.backend.domain.model;

import java.util.Optional;

import kood.matchme.backend.domain.model.valueobject.Create;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.valueobject.Update;

public record Profile(
    Id<Profile> id,
    String aboutMe,

    Id<User> userId) {

  public record New(
      String aboutMe) implements Create<Profile> {
  }

  public record Partial(
      Optional<String> aboutMe) implements Update<Profile> {
  }
}
