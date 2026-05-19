package kood.matchme.backend.domain.model;

import java.util.List;
import java.util.Optional;

import kood.matchme.backend.domain.model.enums.*;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.valueobject.SearchRadius;

public record Preference(
    Id<Preference> id,
    SearchRadius radius,
    Role role,
    List<Gender> genders,

    Id<User> userId) {

  public record New(
      SearchRadius radius,
      Role role,
      List<Gender> genders) {
  }

  public record Partial(
      Optional<SearchRadius> radius,
      Optional<Role> role,
      Optional<List<Gender>> genders) {
  }

}
