package kood.matchme.backend.infrastructure.mapper.domain;

import org.mapstruct.Mapper;

import kood.matchme.backend.domain.model.SeederResult;
import kood.matchme.backend.infrastructure.mapper.MappingConfig;
import kood.matchme.backend.infrastructure.web.resource.seed.SeederResponse;

@Mapper(config = MappingConfig.class)
public interface SeedResultMapper {
  SeederResponse toDto(SeederResult result);
}
