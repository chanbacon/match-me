package kood.matchme.backend.infrastructure.mapper.valueobject;

import java.util.Optional;

import org.mapstruct.Mapper;

import kood.matchme.backend.domain.model.valueobject.TalkativeLevel;

@Mapper(componentModel = "spring")
public interface TalkativeLevelMapper {

  default Integer toInt(TalkativeLevel level) {
    return level.level();
  }

  default TalkativeLevel toTalkativeLevel(Integer level) {
    return new TalkativeLevel(level);
  }

  default Optional<TalkativeLevel> toOptional(Integer level) {
    return Optional.ofNullable(level)
        .map(this::toTalkativeLevel);
  }

}
