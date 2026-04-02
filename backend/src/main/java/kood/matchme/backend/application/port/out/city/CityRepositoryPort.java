package kood.matchme.backend.application.port.out.city;

import kood.matchme.backend.domain.model.City;

public interface CityRepositoryPort {
  /**
   * Creates a city entry
   */
  void save(City city);
}
