package kood.matchme.backend.feature.recommendation.controllers;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kood.matchme.backend.feature.recommendation.services.RecommendationsService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/v1/users/{userId}/recommendations")
@RequiredArgsConstructor
public class UserRecommendationsController {

  private final RecommendationsService recommendationsService;

  @GetMapping
  public ResponseEntity<List<String>> get(
      @PathVariable String userId) {
    var recommendations = recommendationsService.getRecommendations(userId);
    return ResponseEntity.ok(recommendations);
  }

}
