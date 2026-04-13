package kood.matchme.backend.application.port.in.connection;

import kood.matchme.backend.domain.exception.AlreadyExists;
import kood.matchme.backend.domain.exception.NotFound;
import kood.matchme.backend.domain.model.Connection;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;

public interface FriendsRequestUseCase {
  /**
   * Creates a new connection
   * 
   * @throws NotFound      if user with provided id (target of connection) does
   *                       not exist
   * @throws AlreadyExists if connection between two users already exists
   */
  Connection create(Id<User> callerId, Connection.New newConnection);
}
