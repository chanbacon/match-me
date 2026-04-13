package kood.matchme.backend.application.port.out;

import java.util.List;
import java.util.Optional;

import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;

public interface UserDataRepositoryPort<T> {
  /**
   * Finds user data associated with user with given id
   */
  Optional<T> findByUserId(Id<User> userId);

  /**
   * Creates a new user data entry
   */
  void save(T data);

  /**
   * Creates a new user data entries
   */
  void saveAll(List<T> data);
}
