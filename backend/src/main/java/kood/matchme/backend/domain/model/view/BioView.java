package kood.matchme.backend.domain.model.view;

import java.util.List;

import kood.matchme.backend.domain.model.Bio;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.enums.Gender;
import kood.matchme.backend.domain.model.enums.MusicGenre;
import kood.matchme.backend.domain.model.enums.Role;
import kood.matchme.backend.domain.model.enums.TravelPattern;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.valueobject.Location;
import kood.matchme.backend.domain.model.valueobject.TalkativeLevel;

public record BioView(
    Id<Bio> id,
    Gender gender,
    Role role,
    List<MusicGenre> musicGenres,
    List<TravelPattern> travelPatterns,
    TalkativeLevel talkativeLevel,
    Location location,

    List<String> frequentDestinations,
    Id<User> userId) {

  public static BioView of(Bio bio, List<String> frequentDestinations) {
    return new BioView(
        bio.id(),
        bio.gender(),
        bio.role(),
        bio.musicGenres(),
        bio.travelPatterns(),
        bio.talkativeLevel(),
        bio.location(),
        frequentDestinations,
        bio.userId());
  }
}
