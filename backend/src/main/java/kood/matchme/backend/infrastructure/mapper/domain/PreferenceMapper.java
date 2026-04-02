package kood.matchme.backend.infrastructure.mapper.domain;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import kood.matchme.backend.domain.model.Preference;
import kood.matchme.backend.infrastructure.adapter.persistence.entity.PreferenceEntity;
import kood.matchme.backend.infrastructure.mapper.MappingConfig;
import kood.matchme.backend.infrastructure.web.resource.preference.PreferenceRequest;
import kood.matchme.backend.infrastructure.web.resource.preference.PreferenceResponse;

@Mapper(config = MappingConfig.class)
public interface PreferenceMapper {

  @Mapping(target = "user", source = "userId")
  PreferenceEntity toEntity(Preference preference);

  Preference toDomain(PreferenceEntity entity);

  PreferenceResponse toDto(Preference preference);

  Preference.Partial toPartial(PreferenceRequest request);

  Preference.New toNew(PreferenceRequest request);

}
