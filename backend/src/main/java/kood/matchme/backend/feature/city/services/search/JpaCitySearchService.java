package kood.matchme.backend.feature.city.services.search;

import java.util.List;

import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import kood.matchme.backend.feature.city.model.City;
import kood.matchme.backend.feature.city.repository.CityRepository;

/**
 * Simple case insensitive partial match done at SQL level
 */
@Service
@RequiredArgsConstructor
public class JpaCitySearchService implements CitySearchService {

  private final CityRepository cityRepository;

  @Override
  public List<City> search(String name) {
    return cityRepository.findByNameContainingIgnoreCaseOrderByNameAsc(name);
  }

}
