package kood.matchme.backend.application.service;

import kood.matchme.backend.application.port.in.user.UserUpdateUseCase;
import kood.matchme.backend.application.port.out.AccountRepositoryPort;
import kood.matchme.backend.application.port.out.UserRepositoryPort;
import kood.matchme.backend.domain.exception.NotFound;
import kood.matchme.backend.domain.model.Account;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.view.UserView;
import lombok.RequiredArgsConstructor;

@DomainService
@RequiredArgsConstructor
public class UserUpdateService implements UserUpdateUseCase {

  private final UserRepositoryPort userRepository;
  private final AccountRepositoryPort accountRepository;

  @Override
  public UserView update(Id<User> callerId, User.Partial partialUser) {
    var user = userRepository.findById(callerId)
        .orElseThrow(() -> new NotFound("User"));
    var email = accountRepository.findByUserId(callerId)
        .map(Account::email)
        .orElseThrow(() -> new IllegalStateException("Account does not have email"));

    var updated = new User(
        user.id(),
        partialUser.name().orElse(user.name()),
        partialUser.profilePictureUri().orElse(user.profilePictureUri()),
        user.accountId(),
        user.bioId(),
        user.profileId(),
        user.preferenceId(),
        user.connections());

    userRepository.save(updated);

    return UserView.UserDetailsView.of(updated, email);
  }

}
