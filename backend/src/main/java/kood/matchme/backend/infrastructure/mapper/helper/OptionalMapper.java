package kood.matchme.backend.infrastructure.mapper.helper;

import java.util.List;
import java.util.Optional;

import org.mapstruct.Mapper;
import org.mapstruct.TargetType;

import kood.matchme.backend.domain.model.enums.Gender;
import kood.matchme.backend.domain.model.enums.MusicGenre;
import kood.matchme.backend.domain.model.enums.TravelPattern;
import kood.matchme.backend.domain.model.valueobject.Id;

@Mapper(componentModel = "spring")
public interface OptionalMapper {

  default <T> T unwrap(Optional<T> optional) {
    return optional == null ? null : optional.orElse(null);
  }

  default <T> Optional<T> wrap(T value) {
    return Optional.ofNullable(value);
  }

  default <T> Optional<List<Id<T>>> mapIds(List<String> values) {
    return values == null
        ? Optional.empty()
        : Optional.of(values.parallelStream().map(s -> Id.<T>of(s)).toList());
  }

  private <T extends Enum<T>> Optional<List<T>> mapEnums(List<String> values, @TargetType Class<T> enumClass) {
    return values == null
        ? Optional.empty()
        : Optional.of(values.parallelStream().map(s -> Enum.valueOf(enumClass, s)).toList());
  }

  default Optional<List<MusicGenre>> mapMusicGenres(List<String> values) {
    return mapEnums(values, MusicGenre.class);
  }

  default Optional<List<Gender>> mapGenders(List<String> values) {
    return mapEnums(values, Gender.class);
  }

  default Optional<List<TravelPattern>> mapTravelPatterns(List<String> values) {
    return mapEnums(values, TravelPattern.class);
  }

}
