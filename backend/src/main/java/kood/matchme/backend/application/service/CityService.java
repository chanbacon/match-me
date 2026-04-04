package kood.matchme.backend.application.service;

import java.util.List;

import lombok.RequiredArgsConstructor;
import kood.matchme.backend.application.port.in.city.CityQueryUseCase;
import kood.matchme.backend.application.port.out.auth.AuthenticationPort;
import kood.matchme.backend.application.port.out.city.CitySearchPort;
import kood.matchme.backend.domain.exception.NotFound;
import kood.matchme.backend.domain.model.City;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.valueobject.Location;
import kood.matchme.backend.domain.model.valueobject.SearchRadius;

@DomainService
@RequiredArgsConstructor
public class CityService implements CityQueryUseCase {

  private final AuthenticationPort authPort;
  private final CitySearchPort citySearchService;

  @Override
  public City byId(Id<City> id) {
    return citySearchService.findById(id)
        .orElseThrow(() -> new NotFound("City"));
  }

  @Override
  public List<City> byName(String name) {
    return citySearchService.findByName(name);
  }

  @Override
  public List<City> all() {
    return citySearchService.findAll();
  }

  @Override
  public List<City> inRange(Location center, SearchRadius radius) {
    return citySearchService.findInRange(center, radius);
  }

  @Override
  public List<City> ofCurrentUserBioFrequentDestinations() {
    var userId = authPort.getContext().id();
    return citySearchService.findUserBioFrequentDestinations(userId);
  }

}
