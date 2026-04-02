package kood.matchme.backend.application.port.in.connection;

import java.util.List;
import java.util.Optional;

import kood.matchme.backend.domain.model.Connection;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;

public interface FriendsQueryUseCase {
  /**
   * Returns all connections of authenticated user
   */
  List<Connection> all();

  /**
   * Finds connection by its id
   * 
   * @return nothing if authenticated user does not
   *         participate in this connection
   */
  Optional<Connection> byId(Id<Connection> id);

  /**
   * Finds a connection between two users with given ids
   * 
   * @throws AccessDenied if authenticated user id is not one
   *                      of provided ids
   */
  Optional<Connection> between(Id<User> firstId, Id<User> secondId);
}
