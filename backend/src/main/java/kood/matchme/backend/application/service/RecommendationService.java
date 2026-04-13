package kood.matchme.backend.application.service;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import lombok.RequiredArgsConstructor;

import kood.matchme.backend.application.port.in.recommendation.RecommendationQueryUseCase;
import kood.matchme.backend.application.port.out.UserDataRepositoryPort;
import kood.matchme.backend.application.port.out.UserRepositoryPort;
import kood.matchme.backend.application.port.out.auth.AuthenticationPort;
import kood.matchme.backend.domain.exception.NotFound;
import kood.matchme.backend.domain.model.Bio;
import kood.matchme.backend.domain.model.Preference;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.MatchResult;
import kood.matchme.backend.domain.model.enums.Role;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.valueobject.TalkativeLevel;

@DomainService
@RequiredArgsConstructor
public class RecommendationService implements RecommendationQueryUseCase {

  private final AuthenticationPort authPort;
  private final UserRepositoryPort userRepository;
  private final UserDataRepositoryPort<Preference> preferenceRepository;
  private final UserDataRepositoryPort<Bio> bioRepository;

  private final double MAXIMUM_DISTANCE_KM = 5;

  private final double MUSIC_GENRES_WEIGHT = 1;
  private final double TRAVEL_PATTERNS_WEIGHT = 3;
  private final double DESTINATIONS_WEIGHT = 2;

  @Override
  public List<MatchResult> get() {
    var userId = authPort.getContext().id();
    var userIds = userRepository.findAllIds();

    var scores = userIds.parallelStream()
        .flatMap(otherId -> getMatchScoreBetween(userId, otherId)
            .map(score -> new MatchResult(otherId, score))
            .stream())
        .sorted((a, b) -> Double.compare(
            b.score(),
            a.score()))
        .toList();

    return scores;
  }

  @Override
  public Optional<Double> getMatchScoreBetween(Id<User> userId, Id<User> otherId) {
    if (otherId.equals(userId))
      return Optional.empty();

    var userBio = bioRepository.findByUserId(userId)
        .orElseThrow(() -> new NotFound("Bio"));

    var otherBioOpt = bioRepository.findByUserId(otherId);
    if (otherBioOpt.isEmpty())
      return Optional.empty();
    var otherBio = otherBioOpt.get();

    var userPreference = preferenceRepository.findByUserId(userId)
        .orElseThrow(() -> new NotFound("Preference"));

    // distance
    var distance = userBio.location().distance(otherBio.location());

    // hard filter
    var passesHardFilter = (userPreference.role().equals(Role.Both)
        || otherBio.role().equals(Role.Both)
        || userPreference.role().equals(otherBio.role()))
        && userPreference.genders().contains(otherBio.gender())
        && userPreference.radius().radius() >= distance;

    if (!passesHardFilter)
      return Optional.empty();

    // talkativeLevel
    var talkativeLevelDiff = Math.abs(userBio.talkativeLevel().level() - otherBio.talkativeLevel().level());

    // musicGenres
    var commonMusicGenres = new HashSet<>(userBio.musicGenres());
    commonMusicGenres.retainAll(new HashSet<>(otherBio.musicGenres()));

    // travelPatterns
    var commonTravelPatterns = new HashSet<>(userBio.travelPatterns());
    commonTravelPatterns.retainAll(new HashSet<>(otherBio.travelPatterns()));

    // frequentDestinations
    var commonDestinations = new HashSet<>(userBio.frequentDestinationIds());
    commonDestinations.retainAll(new HashSet<>(otherBio.frequentDestinationIds()));

    // match
    var matchingScore = (TalkativeLevel.MAX_TALKATIVE_LEVEL - talkativeLevelDiff)
        + (commonMusicGenres.size()) * MUSIC_GENRES_WEIGHT
        + (commonTravelPatterns.size()) * TRAVEL_PATTERNS_WEIGHT
        + (commonDestinations.size()) * DESTINATIONS_WEIGHT
        + Math.max(0, (MAXIMUM_DISTANCE_KM - distance));

    return Optional.of(matchingScore);
  }

}
