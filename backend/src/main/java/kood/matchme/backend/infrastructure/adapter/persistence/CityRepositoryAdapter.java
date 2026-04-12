package kood.matchme.backend.infrastructure.adapter.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import kood.matchme.backend.application.port.out.city.CitySearchPort;
import kood.matchme.backend.domain.model.City;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.valueobject.Location;
import kood.matchme.backend.domain.model.valueobject.SearchRadius;
import kood.matchme.backend.infrastructure.adapter.persistence.repository.CityJpaRepository;
import kood.matchme.backend.infrastructure.adapter.search.CitySearchByNameCase;
import kood.matchme.backend.infrastructure.adapter.search.CitySearchInRangeCase;
import kood.matchme.backend.infrastructure.mapper.domain.CityMapper;

@Service
@RequiredArgsConstructor
public class CityRepositoryAdapter implements CitySearchPort {

  private final CitySearchByNameCase citySearchByNameService;
  private final CitySearchInRangeCase citySearchInRangeService;
  private final CityJpaRepository cityRepository;
  private final CityMapper mapper;

  @Override
  @Transactional(readOnly = true)
  public Optional<City> findById(Id<City> id) {
    return cityRepository.findById(id.id())
        .map(mapper::toDomain);
  }

  @Override
  @Transactional(readOnly = true)
  public List<City> findAll() {
    return cityRepository.findAll()
        .parallelStream()
        .map(mapper::toDomain)
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<City> findByName(String name) {
    return citySearchByNameService.findByName(name)
        .parallelStream()
        .map(mapper::toDomain)
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<City> findByNameExact(String name) {
    return cityRepository.findByName(name)
        .map(mapper::toDomain);
  }

  @Override
  @Transactional(readOnly = true)
  public List<City> findInRange(Location center, SearchRadius radius) {
    return citySearchInRangeService.findInRangeKm(center.latitude(), center.longitude(), radius.radius())
        .parallelStream()
        .map(mapper::toDomain)
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<City> findUserBioFrequentDestinations(Id<User> userId) {
    return cityRepository.findByBios_User_Id(userId.id())
        .parallelStream()
        .map(mapper::toDomain)
        .toList();
  }

}
