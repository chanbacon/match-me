package kood.matchme.backend.feature.city.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;

import kood.matchme.backend.feature.city.dto.v1.CityCreate;
import kood.matchme.backend.feature.city.dto.v1.CityGet;
import kood.matchme.backend.feature.city.mappers.CityMapper;
import kood.matchme.backend.feature.city.repository.CityRepository;
import kood.matchme.backend.feature.city.services.search.CitySearchService;
import kood.matchme.backend.feature.common.exceptions.ResourceNotFound;

@Service
@RequiredArgsConstructor
public class DefaultCityService implements CityService {

  private final CityRepository cityRepository;
  private final CityMapper cityMapper;
  private final CitySearchService citySearchService;

  @Transactional
  @Override
  public List<CityGet> getAll() {
    return cityRepository.findAll().stream()
        .map(cityMapper::get)
        .toList();
  }

  @Transactional
  @Override
  public CityGet getById(String cityId) {
    var city = cityRepository.findById(cityId)
        .orElseThrow(() -> new ResourceNotFound("City does not exist"));
    return cityMapper.get(city);
  }

  @Transactional
  @Override
  public CityGet create(CityCreate cityCreate) {
    var city = cityMapper.create(cityCreate);
    var saved = cityRepository.save(city);
    return cityMapper.get(saved);
  }

  @Transactional
  @Override
  public List<CityGet> searchByName(String name) {
    var cities = citySearchService.search(name);
    return cities.stream().map(cityMapper::get).toList();
  }

}
