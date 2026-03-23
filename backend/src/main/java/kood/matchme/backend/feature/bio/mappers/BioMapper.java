package kood.matchme.backend.feature.bio.mappers;

import java.util.HashSet;
import java.util.List;
import java.util.stream.Collectors;

import org.mapstruct.*;
import org.springframework.beans.factory.annotation.Autowired;

import kood.matchme.backend.feature.city.model.City;
import kood.matchme.backend.feature.city.repository.CityRepository;
import kood.matchme.backend.feature.common.exceptions.ResourceNotFound;
import kood.matchme.backend.feature.bio.dto.v1.BioCreate;
import kood.matchme.backend.feature.bio.dto.v1.BioGet;
import kood.matchme.backend.feature.bio.dto.v1.BioUpdate;
import kood.matchme.backend.feature.bio.model.Bio;
import kood.matchme.backend.feature.user.model.User;

/**
 * Mapper between bio DTOs and JPA entities
 */
@Mapper(componentModel = "spring")
public abstract class BioMapper {

  @Autowired
  private CityRepository cityRepository;

  // GET
  public abstract BioGet get(Bio bio);

  // POST
  @Mapping(target = "id", ignore = true)
  public abstract Bio create(BioCreate bio, User user);

  // PUT
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "user", ignore = true)
  public abstract Bio replace(@MappingTarget Bio bio, BioCreate bioCreate);

  // PATCH
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "user", ignore = true)
  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  public abstract Bio update(@MappingTarget Bio bio, BioUpdate update);

  /**
   * After creating Bio entity, make it accessible through `user.bio`
   * field without clearing db cache and refetching user
   * 
   * @param bio  newly created bio
   * @param user user with which link will be made
   */
  @AfterMapping
  protected void linkRelations(@MappingTarget Bio bio, BioCreate bioCreate, User user) {
    user.setBio(bio);
  }

  /**
   * Materializes list of city ids into City objects fetched from repository and
   * ensures that all supplied ids are valid
   */
  protected List<City> decodeCities(List<String> cityIds) {
    if (cityIds == null)
      return null;

    var cities = cityRepository.findAllById(cityIds);

    var foundIds = cities.stream()
        .map(City::getId)
        .collect(Collectors.toSet());

    var unknownIds = new HashSet<>(cityIds);
    unknownIds.removeAll(foundIds);

    if (unknownIds.size() > 0) {
      throw new ResourceNotFound(
          "Cities with following ids do not exist: " + String.join(", ", unknownIds));
    }

    return cities;
  }

  /**
   * Encodes each City object as its id
   */
  protected List<String> encodeCities(List<City> cities) {
    return cities.stream()
        .map(City::getId)
        .toList();
  }

}
