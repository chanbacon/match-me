package kood.matchme.backend.application.port.in.user;

import kood.matchme.backend.domain.model.User;

public interface UserUpdateUseCase {
  /**
   * Updates user
   */
  User update(User.Partial partialUser);
}