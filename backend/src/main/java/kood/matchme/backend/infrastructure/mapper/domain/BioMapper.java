package kood.matchme.backend.infrastructure.mapper.domain;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import kood.matchme.backend.domain.model.Bio;
import kood.matchme.backend.domain.model.valueobject.Location;
import kood.matchme.backend.domain.model.view.BioView;
import kood.matchme.backend.infrastructure.adapter.persistence.entity.BioEntity;
import kood.matchme.backend.infrastructure.mapper.MappingConfig;
import kood.matchme.backend.infrastructure.web.resource.bio.BioRequest;
import kood.matchme.backend.infrastructure.web.resource.bio.BioResponse;

@Mapper(config = MappingConfig.class)
public interface BioMapper {

  @Mapping(target = ".", source = "location")
  @Mapping(target = "user", source = "userId")
  @Mapping(target = "frequentDestinations", source = "frequentDestinationIds")
  BioEntity toEntity(Bio bio);

  @Mapping(target = "location", source = ".")
  @Mapping(target = "frequentDestinationIds", source = "frequentDestinations")
  Bio toDomain(BioEntity entity);

  @Mapping(target = ".", source = "location")
  BioResponse toDto(BioView bio);

  @Mapping(target = "location", source = ".")
  Bio.Partial toPartial(BioRequest request);

  @Mapping(target = "location", source = ".")
  Bio.New toNew(BioRequest request);

  default Location toLocation(BioRequest request) {
    return request.latitude() != null && request.longitude() != null
        ? new Location(request.latitude(), request.longitude())
        : null;
  }

}
