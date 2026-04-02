package kood.matchme.backend.infrastructure.adapter.search;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kood.matchme.backend.infrastructure.adapter.persistence.entity.CityEntity;
import kood.matchme.backend.infrastructure.adapter.persistence.repository.CityJpaRepository;
import lombok.RequiredArgsConstructor;

/**
 * Simple case insensitive partial match done at SQL level
 */
@Service
@RequiredArgsConstructor
public class JpaCitySearchService implements CitySearchInRangeCase, CitySearchByNameCase {

  private final CityJpaRepository cityRepository;

  @Override
  @Transactional(readOnly = true)
  public List<CityEntity> findByName(String name) {
    return cityRepository.findByNameContainingIgnoreCaseOrderByNameAsc(name);
  }

  @Override
  @Transactional(readOnly = true)
  public List<CityEntity> findInRangeKm(double latitude, double longitude, double radius) {
    return cityRepository.findInRangeKm(latitude, longitude, radius);
  }

}
