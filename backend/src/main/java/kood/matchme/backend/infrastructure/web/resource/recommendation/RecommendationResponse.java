package kood.matchme.backend.infrastructure.web.resource.recommendation;

public record RecommendationResponse(
    String userId,
    Double score) {
}
