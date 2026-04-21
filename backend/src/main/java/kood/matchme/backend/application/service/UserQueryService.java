package kood.matchme.backend.application.service;

import lombok.RequiredArgsConstructor;

import kood.matchme.backend.application.port.in.user.UserQueryUseCase;
import kood.matchme.backend.application.port.out.AccountRepositoryPort;
import kood.matchme.backend.application.port.out.ConnectionRepositoryPort;
import kood.matchme.backend.application.port.out.UserRepositoryPort;
import kood.matchme.backend.domain.exception.NotFound;
import kood.matchme.backend.domain.model.*;
import kood.matchme.backend.domain.model.enums.ConnectionStatus;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.view.UserView;
import kood.matchme.backend.domain.model.view.UserView.*;

@DomainService
@RequiredArgsConstructor
public class UserQueryService implements UserQueryUseCase {

  private final UserRepositoryPort userRepository;
  private final AccountRepositoryPort accountRepository;
  private final ConnectionRepositoryPort connectionRepository;
  private final RecommendationService recommendationService;

  @Override
  public UserView byId(Id<User> callerId, Id<User> userId) {
    var user = userRepository.findById(userId)
        .orElseThrow(() -> new NotFound("User"));

    // query self
    if (callerId.equals(userId)) {
      var email = accountRepository.findByUserId(callerId)
          .map(Account::email)
          .orElseThrow(() -> new IllegalStateException("Account does not have email"));
      return UserDetailsView.of(user, email);
    }

    // query friend
    var areConnected = connectionRepository.findByParticipantIds(callerId, userId)
        .filter(c -> c.status().equals(ConnectionStatus.Accepted)
            || c.status().equals(ConnectionStatus.Pending))
        .isPresent();

    if (areConnected)
      return UserFriendView.of(user);

    // query recommendation
    var isRecommended = recommendationService.getMatchScoreBetween(
        callerId, userId)
        .isPresent();

    if (isRecommended)
      return UserPublicView.of(user);

    // hide otherwise
    throw new NotFound("User");
  }

}
