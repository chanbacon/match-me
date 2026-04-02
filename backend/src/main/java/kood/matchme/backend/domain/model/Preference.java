package kood.matchme.backend.domain.model;

import java.util.List;
import java.util.Optional;

import kood.matchme.backend.domain.model.enums.*;
import kood.matchme.backend.domain.model.valueobject.Create;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.valueobject.SearchRadius;
import kood.matchme.backend.domain.model.valueobject.TalkativeLevel;
import kood.matchme.backend.domain.model.valueobject.Update;

public record Preference(
    Id<Preference> id,
    SearchRadius radius,
    TalkativeLevel talkativeLevel,
    Role role,
    List<Gender> genders,

    Id<User> userId) {

  public record New(
      SearchRadius radius,
      TalkativeLevel talkativeLevel,
      Role role,
      List<Gender> genders) implements Create<Preference> {
  }

  public record Partial(
      Optional<SearchRadius> radius,
      Optional<TalkativeLevel> talkativeLevel,
      Optional<Role> role,
      Optional<List<Gender>> genders) implements Update<Preference> {
  }

}
