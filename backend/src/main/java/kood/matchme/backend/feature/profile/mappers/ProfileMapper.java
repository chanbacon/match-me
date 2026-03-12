package kood.matchme.backend.feature.profile.mappers;

import org.mapstruct.*;

import kood.matchme.backend.feature.profile.dto.v1.*;
import kood.matchme.backend.feature.profile.model.Profile;
import kood.matchme.backend.feature.user.model.User;

/**
 * Mapper between Profile DTOs and JPA entities
 */
@Mapper(componentModel = "spring")
public abstract class ProfileMapper {

  // GET
  public abstract ProfileGet get(Profile profile);

  // POST
  @Mapping(target = "id", ignore = true)
  public abstract Profile create(ProfileCreate profile, User user);

  // PUT
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "user", ignore = true)
  public abstract Profile replace(@MappingTarget Profile profile, ProfileCreate profileCreate);

  // PATCH
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "user", ignore = true)
  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  public abstract Profile update(@MappingTarget Profile profile, ProfileUpdate update);

  /**
   * After creating Profile entity, make it accessible through `user.profile`
   * field without clearing db cache and refetching user
   * 
   * @param profile newly created profile
   * @param user user with which link will be made
   */
  @AfterMapping
  protected void linkRelations(@MappingTarget Profile profile, ProfileCreate profileCreate, User user) {
    user.setProfile(profile);
  }

}
