package kood.matchme.backend.feature.city.services;

import java.util.List;

import kood.matchme.backend.feature.city.dto.v1.CityCreate;
import kood.matchme.backend.feature.city.dto.v1.CityGet;
import kood.matchme.backend.feature.common.exceptions.ResourceNotFound;

/**
 * Service for managing cities
 */
public interface CityService {
  /**
   * Retrieves all cities
   */
  List<CityGet> getAll();

  /**
   * Find city by its id
   * 
   * @throws ResourceNotFound if city with given id does not exist
   */
  CityGet getById(String cityId);

  /**
   * Looks for city by its name
   * 
   * @return list of best matches
   */
  List<CityGet> searchByName(String name);

  /**
   * Creates new city
   */
  CityGet create(CityCreate cityCreate);
}
