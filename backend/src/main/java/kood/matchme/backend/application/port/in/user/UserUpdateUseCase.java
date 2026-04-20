package kood.matchme.backend.application.port.in.user;

import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.view.UserView;

public interface UserUpdateUseCase {
  /**
   * Updates user
   */
  UserView update(Id<User> callerId, User.Partial partialUser);
}