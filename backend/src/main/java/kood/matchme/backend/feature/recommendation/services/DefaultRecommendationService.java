package kood.matchme.backend.feature.recommendation.services;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kood.matchme.backend.feature.user.model.User;
import kood.matchme.backend.feature.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DefaultRecommendationService implements RecommendationsService {

  private final UserRepository userRepository;

  private final int MAX_RECOMMENDATIONS = 10;

  @Transactional(readOnly = true)
  @Override
  public List<String> getRecommendations(String userId) {
    var users = userRepository.findAll();

    var recommended = users.stream()
      // .filter(u -> u.getBio())
      .limit(MAX_RECOMMENDATIONS)
      .map(User::getId)
      .toList();

    return recommended;
  }
  
}
