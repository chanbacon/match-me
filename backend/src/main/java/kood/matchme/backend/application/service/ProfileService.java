package kood.matchme.backend.application.service;

import lombok.RequiredArgsConstructor;

import kood.matchme.backend.application.port.in.connection.FriendsQueryUseCase;
import kood.matchme.backend.application.port.in.recommendation.RecommendationQueryUseCase;
import kood.matchme.backend.application.port.in.userdata.ProfileUseCase;
import kood.matchme.backend.application.port.out.UserDataRepositoryPort;
import kood.matchme.backend.domain.model.Connection;
import kood.matchme.backend.domain.model.Profile;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.enums.ConnectionStatus;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.exception.AlreadyExists;
import kood.matchme.backend.domain.exception.NotFound;

@DomainService
@RequiredArgsConstructor
public class ProfileService implements ProfileUseCase {

  private final UserDataRepositoryPort<Profile> repository;
  private final FriendsQueryUseCase friendsQueryService;
  private final RecommendationQueryUseCase recommendationService;

  @Override
  public Profile get(Id<User> callerId) {
    return repository.findByUserId(callerId)
        .orElseThrow(() -> new NotFound("Profile"));
  }

  @Override
  public Profile get(Id<User> callerId, Id<User> otherId) {
    if (callerId.equals(otherId))
      return repository.findByUserId(otherId)
          .orElseThrow(() -> new NotFound("Profile"));

    var connectionStatus = friendsQueryService.between(otherId, callerId)
        .map(Connection::status);

    var areFriends = connectionStatus
        .filter(ConnectionStatus.Accepted::equals)
        .isPresent();
    var isFriendshipPending = connectionStatus
        .filter(ConnectionStatus.Pending::equals)
        .isPresent();
    var isRecommended = recommendationService.get(callerId).parallelStream()
        .anyMatch(m -> m.userId().equals(otherId));

    if (!(isRecommended || isFriendshipPending || areFriends))
      throw new NotFound("User");

    return repository.findByUserId(otherId)
        .orElseThrow(() -> new NotFound("Profile"));
  }

  @Override
  public Profile create(Id<User> callerId, Profile.New newProfile) {
    var existing = repository.findByUserId(callerId);

    if (existing.isPresent())
      throw new AlreadyExists("Profile");

    var profile = new Profile(
        Id.random(),
        newProfile.aboutMe(),
        callerId);

    repository.save(profile);
    return profile;
  }

  @Override
  public Profile replace(Id<User> callerId, Profile.New newProfile) {
    var existing = repository.findByUserId(callerId);

    if (existing.isEmpty())
      throw new NotFound("Profile");

    var profile = new Profile(
        Id.random(),
        newProfile.aboutMe(),
        callerId);

    repository.save(profile);
    return profile;
  }

  @Override
  public Profile update(Id<User> callerId, Profile.Partial updates) {
    var original = get(callerId);

    var profile = new Profile(
        original.id(),
        updates.aboutMe().orElse(original.aboutMe()),
        original.userId());

    repository.save(profile);
    return profile;
  }

}
