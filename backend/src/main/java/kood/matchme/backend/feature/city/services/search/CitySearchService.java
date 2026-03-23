package kood.matchme.backend.feature.city.services.search;

import java.util.List;

import kood.matchme.backend.feature.city.model.City;

public interface CitySearchService {
  /**
   * Looks for city by its name
   * 
   * @return list of best matches
   */
  List<City> search(String name);
}
