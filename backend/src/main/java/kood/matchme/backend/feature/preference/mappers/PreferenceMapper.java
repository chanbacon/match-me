package kood.matchme.backend.feature.preference.mappers;

import org.mapstruct.*;

import kood.matchme.backend.feature.preference.dto.v1.*;
import kood.matchme.backend.feature.preference.model.Preference;
import kood.matchme.backend.feature.user.model.User;

/**
 * Mapper between preference DTOs and JPA entities
 */
@Mapper(componentModel = "spring")
public abstract class PreferenceMapper {

  // GET
  public abstract PreferenceGet get(Preference preference);

  // POST
  @Mapping(target = "id", ignore = true)
  public abstract Preference create(PreferenceCreate preference, User user);

  // PUT
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "user", ignore = true)
  public abstract Preference replace(@MappingTarget Preference preference, PreferenceCreate preferenceCreate);

  // PATCH
  @Mapping(target = "id", ignore = true)
  @Mapping(target = "user", ignore = true)
  @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
  public abstract Preference update(@MappingTarget Preference preference, PreferenceUpdate update);

  /**
   * After creating Preference entity, make it accessible through
   * `user.preference` field without clearing db cache and refetching user
   * 
   * @param preference newly created preference
   * @param user       user with which link will be made
   */
  @AfterMapping
  protected void linkRelations(@MappingTarget Preference preference, PreferenceCreate preferenceCreate, User user) {
    user.setPreference(preference);
  }

}
