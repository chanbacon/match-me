package kood.matchme.backend.infrastructure.mapper.domain;

import org.mapstruct.Mapper;

import kood.matchme.backend.domain.model.MatchResult;
import kood.matchme.backend.infrastructure.mapper.MappingConfig;
import kood.matchme.backend.infrastructure.web.resource.recommendation.RecommendationResponse;

@Mapper(config = MappingConfig.class)
public interface RecommendationMapper {
  RecommendationResponse toDto(MatchResult result);
}
