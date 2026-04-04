package kood.matchme.backend.application.port.out.city;

import java.util.List;
import java.util.Optional;

import kood.matchme.backend.domain.model.City;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.valueobject.Location;
import kood.matchme.backend.domain.model.valueobject.SearchRadius;

public interface CitySearchPort {
  /**
   * Finds a city by its id
   */
  Optional<City> findById(Id<City> id);

  /**
   * Returns all cities
   */
  List<City> findAll();

  /**
   * Finds cities that most closely match provided name
   */
  List<City> findByName(String name);

  /**
   * Finds city by exact name match
   */
  Optional<City> findByNameExact(String name);

  /**
   * Finds cities that lie inside of circle with given radius and center
   * 
   * @param center the center of the search circle (in geo coordinates)
   * @param radius the radius of the search circle (in kilometers)
   * 
   * @return list of cities ordered from closest to furthest
   */
  List<City> findInRange(Location center, SearchRadius radius);

  /**
   * Returns list of frequent destinations that user with given id specified in
   * their bio
   */
  List<City> findUserBioFrequentDestinations(Id<User> userId);
}
