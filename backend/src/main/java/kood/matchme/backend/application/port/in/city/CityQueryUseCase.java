package kood.matchme.backend.application.port.in.city;

import java.util.List;

import kood.matchme.backend.domain.exception.NotFound;
import kood.matchme.backend.domain.model.City;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.valueobject.Location;
import kood.matchme.backend.domain.model.valueobject.SearchRadius;

public interface CityQueryUseCase {
  /**
   * Finds city with given id
   * 
   * @throws NotFound
   */
  City byId(Id<City> id);

  /**
   * Finds cities with names that most closely match provided name
   */
  List<City> byName(String name);

  /**
   * Returns all cities
   */
  List<City> all();

  /**
   * Finds cities that lie inside of circle with given radius and center
   * 
   * @param center the center of the search circle (in geo coordinates)
   * @param radius the radius of the search circle (in kilometers)
   * 
   * @return list of cities ordered from closest to furthest
   */
  List<City> inRange(Location center, SearchRadius radius);

  /**
   * Returns list of cities that authenticated user specified in their bio
   */
  List<City> ofCurrentUserBioFrequentDestinations();
}
