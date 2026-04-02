package kood.matchme.backend.infrastructure.mapper.valueobject;

import java.util.Optional;

import org.mapstruct.Mapper;

import kood.matchme.backend.domain.model.valueobject.SearchRadius;

@Mapper(componentModel = "spring")
public interface SearchRadiusMapper {

  default Double toDouble(SearchRadius radius) {
    return radius.radius();
  }

  default SearchRadius toSearchRadius(Double radius) {
    return new SearchRadius(radius);
  }

  default Optional<SearchRadius> toOptional(Double radius) {
    return Optional.ofNullable(radius)
        .map(this::toSearchRadius);
  }

}
