package kood.matchme.backend.application.port.in.user;

import kood.matchme.backend.domain.exception.AccessDenied;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.view.UserView;

public interface UserQueryUseCase {
  /**
   * Returns view of user with given id. Amount of information provided
   * depends on whether users are connected or recommended
   * 
   * @throws AccessDenied if unauthenticated
   * 
   * @return {@link UserView.UserPublicView} if user is recommended to the
   *         authenticated user
   * @return {@link UserView.UserFriendView} if user is connected with to the
   *         authenticated user
   * @return {@link UserView.UserDetailsView} if user is to the authenticated user
   */
  UserView byId(Id<User> callerId, Id<User> userId);
}
