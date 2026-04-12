package kood.matchme.backend.domain.model;

import kood.matchme.backend.domain.model.valueobject.Id;

public record MatchResult(
    Id<User> userId,
    double score) {
}
