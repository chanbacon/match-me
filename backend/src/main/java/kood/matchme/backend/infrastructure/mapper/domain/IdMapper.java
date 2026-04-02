package kood.matchme.backend.infrastructure.mapper.domain;

import java.util.Optional;
import java.util.UUID;

import org.mapstruct.Mapper;
import kood.matchme.backend.domain.model.valueobject.Id;

@Mapper(componentModel = "spring")
public interface IdMapper {

  default <T> Id<T> map(String value) {
    return Id.of(value);
  }

  default <T> Id<T> map(UUID value) {
    return new Id<>(value);
  }

  default UUID map(Id<?> id) {
    return id.id();
  }

  default <T> String id(Optional<Id<T>> pid) {
    return pid
        .map(Id::id)
        .map(UUID::toString)
        .orElse(null);
  }

}
