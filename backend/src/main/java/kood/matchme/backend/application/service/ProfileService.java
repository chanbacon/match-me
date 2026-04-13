package kood.matchme.backend.application.service;

import lombok.RequiredArgsConstructor;
import kood.matchme.backend.application.port.in.connection.FriendsQueryUseCase;
import kood.matchme.backend.application.port.in.recommendation.RecommendationQueryUseCase;
import kood.matchme.backend.application.port.in.userdata.ProfileUseCase;
import kood.matchme.backend.application.port.out.UserDataRepositoryPort;
import kood.matchme.backend.application.port.out.auth.AuthenticationPort;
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
  private final AuthenticationPort auth;
  private final FriendsQueryUseCase friendsQueryService;
  private final RecommendationQueryUseCase recommendationService;

  @Override
  public Profile get() {
    var userId = auth.getContext().id();
    return repository.findByUserId(userId)
        .orElseThrow(() -> new NotFound("Profile"));
  }

  @Override
  public Profile get(Id<User> otherId) {
    var userId = auth.getContext().id();

    if (userId.equals(otherId))
      return repository.findByUserId(otherId)
          .orElseThrow(() -> new NotFound("Profile"));

    var connectionStatus = friendsQueryService.between(otherId, userId)
        .map(Connection::status);

    var areFriends = connectionStatus
        .filter(ConnectionStatus.Accepted::equals)
        .isPresent();
    var isFriendshipPending = connectionStatus
        .filter(ConnectionStatus.Pending::equals)
        .isPresent();
    var isRecommended = recommendationService.get(userId).parallelStream()
        .anyMatch(m -> m.userId().equals(otherId));

    if (!(isRecommended || isFriendshipPending || areFriends))
      throw new NotFound("User");

    return repository.findByUserId(otherId)
        .orElseThrow(() -> new NotFound("Profile"));
  }

  @Override
  public Profile create(Profile.New newProfile) {
    var userId = auth.getContext().id();
    var existing = repository.findByUserId(userId);

    if (existing.isPresent())
      throw new AlreadyExists("Profile");

    var profile = new Profile(
        Id.random(),
        newProfile.aboutMe(),
        userId);

    repository.save(profile);
    return profile;
  }

  @Override
  public Profile replace(Profile.New newProfile) {
    var userId = auth.getContext().id();
    var existing = repository.findByUserId(userId);

    if (existing.isEmpty())
      throw new NotFound("Profile");

    var profile = new Profile(
        Id.random(),
        newProfile.aboutMe(),
        userId);

    repository.save(profile);
    return profile;
  }

  @Override
  public Profile update(Profile.Partial updates) {
    var original = get();

    var profile = new Profile(
        original.id(),
        updates.aboutMe().orElse(original.aboutMe()),
        original.userId());

    repository.save(profile);
    return profile;
  }

}
