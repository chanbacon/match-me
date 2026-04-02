package kood.matchme.backend.application.service;

import kood.matchme.backend.application.port.in.user.UserUpdateUseCase;
import kood.matchme.backend.application.port.out.UserRepositoryPort;
import kood.matchme.backend.application.port.out.auth.AuthenticationPort;
import kood.matchme.backend.domain.exception.NotFound;
import kood.matchme.backend.domain.model.User;
import lombok.RequiredArgsConstructor;

@DomainService
@RequiredArgsConstructor
public class UserUpdateService implements UserUpdateUseCase {

  private final AuthenticationPort authPort;
  private final UserRepositoryPort userRepository;

  @Override
  public User update(User.Partial partialUser) {
    var userId = authPort.getContext().id();
    
    var user = userRepository.findById(userId)
        .orElseThrow(() -> new NotFound("User"));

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
    return updated;
  }

}
