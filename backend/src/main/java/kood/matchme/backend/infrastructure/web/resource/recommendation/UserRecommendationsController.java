package kood.matchme.backend.infrastructure.web.resource.recommendation;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kood.matchme.backend.application.port.in.recommendation.RecommendationQueryUseCase;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/users/{userId}/recommendations")
@PreAuthorize("#userId == authentication.principal")
@RequiredArgsConstructor
public class UserRecommendationsController {

  private final RecommendationQueryUseCase recommendationService;

  @GetMapping
  public ResponseEntity<List<RecommendationResponse>> get(
      @PathVariable String userId) {
    var recommendations = recommendationService.get()
        .stream()
        .map(r -> new RecommendationResponse(r.id().toString()))
        .toList();
    return ResponseEntity.ok(recommendations);
  }

}
