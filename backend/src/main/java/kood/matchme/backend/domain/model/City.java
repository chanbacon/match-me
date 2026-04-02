package kood.matchme.backend.domain.model;

import kood.matchme.backend.domain.model.valueobject.Create;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.valueobject.Location;

public record City(
    Id<City> id,
    String name,
    Location location) {

  public record New(
      String name,
      Location location) implements Create<City> {
  }
}
