package kood.matchme.backend.domain.model;

import java.util.List;
import java.util.Optional;

import kood.matchme.backend.domain.model.enums.*;
import kood.matchme.backend.domain.model.valueobject.Create;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.valueobject.Location;
import kood.matchme.backend.domain.model.valueobject.TalkativeLevel;
import kood.matchme.backend.domain.model.valueobject.Update;

public record Bio(
    Id<Bio> id,
    Gender gender,
    Role role,
    List<MusicGenre> musicGenres,
    List<TravelPattern> travelPatterns,
    TalkativeLevel talkativeLevel,
    Location location,

    List<Id<City>> frequentDestinationIds,
    Id<User> userId) {

  public record New(
      Gender gender,
      Role role,
      List<MusicGenre> musicGenres,
      List<TravelPattern> travelPatterns,
      TalkativeLevel talkativeLevel,
      Location location,
      List<String> frequentDestinations) implements Create<Bio> {
  }

  public record Partial(
      Optional<Gender> gender,
      Optional<Role> role,
      Optional<List<MusicGenre>> musicGenres,
      Optional<List<TravelPattern>> travelPatterns,
      Optional<TalkativeLevel> talkativeLevel,
      Optional<Location> location,
      Optional<List<String>> frequentDestinations) implements Update<Bio> {
  }
}
