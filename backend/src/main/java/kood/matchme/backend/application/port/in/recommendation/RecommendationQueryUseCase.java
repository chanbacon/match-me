package kood.matchme.backend.application.port.in.recommendation;

import java.util.List;
import java.util.Optional;

import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;

public interface RecommendationQueryUseCase {
  /**
   * Returns list of recommended user ids for authenticated user. The order is
   * descending, starting from the best match to the worst.
   */
  List<Id<User>> get();

  /**
   * Returns matching score between authenticated user and other user.
   * The higher the score - the better.
   * 
   * @return {@link Optional.empty} if other user is bad match
   */
  Optional<Double> getMatchScoreWith(Id<User> otherId);
}
