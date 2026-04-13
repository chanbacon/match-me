package kood.matchme.backend.application.port.out;

import java.util.List;
import java.util.Optional;

import kood.matchme.backend.domain.model.Connection;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;

public interface ConnectionRepositoryPort {
  /**
   * Creates a new connection entry
   */
  void save(Connection connection);

  /**
   * Creates new connection entries
   */
  void saveAll(List<Connection> connections);

  /**
   * Finds all connections in which user with given id is either initiator or
   * receiver
   */
  List<Connection> findByUserId(Id<User> userId);

  /**
   * Finds a connection by its id
   */
  Optional<Connection> findById(Id<Connection> id);

  /**
   * Finds a connection by initiator and receiver ids
   */
  Optional<Connection> findByInitiatorAndReceiver(Id<User> initiatorId, Id<User> receiverId);

  /**
   * Finds a connection between two users
   */
  Optional<Connection> findByParticipantIds(Id<User> firstId, Id<User> secondId);
}
