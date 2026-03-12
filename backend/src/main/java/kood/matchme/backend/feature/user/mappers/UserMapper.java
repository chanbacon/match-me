package kood.matchme.backend.feature.user.mappers;

import org.mapstruct.Mapper;

import kood.matchme.backend.feature.user.dto.UserGet;
import kood.matchme.backend.feature.user.model.User;

/**
 * Mapper between User DTOs and JPA entities
 */
@Mapper(componentModel = "spring")
public abstract class UserMapper {

  // GET
  public abstract UserGet toGet(User user);
  
}
