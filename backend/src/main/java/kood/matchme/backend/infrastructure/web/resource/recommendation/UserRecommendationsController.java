package kood.matchme.backend.infrastructure.web.resource.recommendation;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

import kood.matchme.backend.application.port.in.recommendation.RecommendationQueryUseCase;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.infrastructure.mapper.domain.RecommendationMapper;

@RestController
@RequestMapping("/api/users/{userId}/recommendations")
@PreAuthorize("#userId == authentication.principal")
@RequiredArgsConstructor
public class UserRecommendationsController {

  private final int MAX_RECOMMENDATIONS_RETURNED = 10;

  private final RecommendationQueryUseCase recommendationService;
  private final RecommendationMapper mapper;

  @GetMapping
  public ResponseEntity<List<RecommendationResponse>> get(
      @PathVariable String userId,
      Authentication auth) {
    var id = Id.<User>of(auth.getPrincipal().toString());
    List<RecommendationResponse> recommendations = recommendationService.get(id)
        .parallelStream()
        .limit(MAX_RECOMMENDATIONS_RETURNED)
        .map(mapper::toDto)
        .toList();
    return ResponseEntity.ok(recommendations);
  }

}
