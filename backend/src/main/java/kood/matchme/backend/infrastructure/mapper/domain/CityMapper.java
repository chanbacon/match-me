package kood.matchme.backend.infrastructure.mapper.domain;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import kood.matchme.backend.domain.model.City;
import kood.matchme.backend.infrastructure.adapter.persistence.entity.CityEntity;
import kood.matchme.backend.infrastructure.mapper.MappingConfig;
import kood.matchme.backend.infrastructure.web.resource.city.CityRequest;
import kood.matchme.backend.infrastructure.web.resource.city.CityResponse;

@Mapper(config = MappingConfig.class)
public interface CityMapper {

  @Mapping(target = "location", source = ".")
  @Mapping(target = "name", source = "name")
  City toDomain(CityEntity entity);

  @Mapping(target = ".", source = "location")
  CityResponse toDto(City bio);

  @Mapping(target = ".", source = "location")
  @Mapping(target = "bios", ignore = true)
  CityEntity toEntity(City city);

  @Mapping(target = "location", source = ".")
  City.New toNew(CityRequest request);

}
