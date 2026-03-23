package kood.matchme.backend.feature.city.mappers;

import org.mapstruct.*;

import kood.matchme.backend.feature.city.dto.v1.*;
import kood.matchme.backend.feature.city.model.City;

/**
 * Mapper between City DTOs and JPA entities
 */
@Mapper(componentModel = "spring")
public abstract class CityMapper {

  // GET
  public abstract CityGet get(City city);

  // POST
  @Mapping(target = "id", ignore = true)
  public abstract City create(CityCreate city);

}
