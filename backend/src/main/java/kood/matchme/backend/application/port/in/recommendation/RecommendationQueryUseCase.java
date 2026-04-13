package kood.matchme.backend.application.port.in.recommendation;

import java.util.List;
import java.util.Optional;

import kood.matchme.backend.domain.model.MatchResult;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;

public interface RecommendationQueryUseCase {
  /**
   * Returns list of recommended user ids for authenticated user. The order is
   * descending, starting from the best match to the worst.
   */
  List<MatchResult> get(Id<User> userId);

  /**
   * Returns matching score between 2 users.
   * The higher the score - the better.
   * 
   * @return {@link Optional.empty} if other user is bad match
   */
  Optional<Double> getMatchScoreBetween(Id<User> userId, Id<User> otherId);
}
