package kood.matchme.backend.infrastructure.mapper.domain;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import kood.matchme.backend.domain.model.Profile;
import kood.matchme.backend.infrastructure.adapter.persistence.entity.ProfileEntity;
import kood.matchme.backend.infrastructure.mapper.MappingConfig;
import kood.matchme.backend.infrastructure.web.resource.profile.ProfileRequest;
import kood.matchme.backend.infrastructure.web.resource.profile.ProfileResponse;

@Mapper(config = MappingConfig.class)
public interface ProfileMapper {
  @Mapping(target = "user", source = "userId")
  ProfileEntity toEntity(Profile profile);

  Profile toDomain(ProfileEntity entity);

  ProfileResponse toDto(Profile profile);

  Profile.New toNew(ProfileRequest request);

  Profile.Partial toPartial(ProfileRequest request);
}
