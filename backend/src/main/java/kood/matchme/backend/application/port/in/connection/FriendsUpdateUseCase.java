package kood.matchme.backend.application.port.in.connection;

import kood.matchme.backend.domain.model.Connection;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;

public interface FriendsUpdateUseCase {
  /**
   * Updates existing connection
   * 
   * @throws NotFound     if connection with given id does not exist
   * @throws AccessDenied if caller is not participant of the
   *                      connection or tries to set state to Pending
   */
  Connection update(Id<User> callerId, Id<Connection> connectionId, Connection.Partial partialConnection);
}
