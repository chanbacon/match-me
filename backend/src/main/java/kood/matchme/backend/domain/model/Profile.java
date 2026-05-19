package kood.matchme.backend.domain.model;

import java.util.Optional;

import kood.matchme.backend.domain.model.valueobject.Id;

public record Profile(
    Id<Profile> id,
    String aboutMe,

    Id<User> userId) {

  public record New(
      String aboutMe) {
  }

  public record Partial(
      Optional<String> aboutMe) {
  }
}
