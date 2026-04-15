package kood.matchme.backend.application.port.out;

import java.util.List;
import java.util.Optional;

import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;

public interface UserRepositoryPort {
  /**
   * Returns all users
   */
  List<User> findAll();

  /**
   * Returns ids of all users
   */
  List<Id<User>> findAllIds();

  /**
   * Returns ids of users that are not connected with user
   */
  List<Id<User>> findAllNotConnected(Id<User> userId);

  /**
   * Finds user by their id
   */
  Optional<User> findById(Id<User> userId);

  /**
   * Saves user state
   */
  void save(User user);

  /**
   * Deletes all users
   */
  void deleteAll();
}
