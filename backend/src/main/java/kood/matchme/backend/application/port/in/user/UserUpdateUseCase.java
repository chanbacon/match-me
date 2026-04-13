package kood.matchme.backend.application.port.in.user;

import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;

public interface UserUpdateUseCase {
  /**
   * Updates user
   */
  User update(Id<User> callerId, User.Partial partialUser);
}