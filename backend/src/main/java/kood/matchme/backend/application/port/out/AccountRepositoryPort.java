package kood.matchme.backend.application.port.out;

import java.util.Optional;

import kood.matchme.backend.domain.model.Account;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Email;
import kood.matchme.backend.domain.model.valueobject.Id;

public interface AccountRepositoryPort {
  /**
   * Creates a new account entry
   */
  void save(Account account);

  /**
   * Finds an account that has given email
   */
  Optional<Account> findByEmail(Email email);

  /**
   * Finds an account associated with given user id
   */
  Optional<Account> findByUserId(Id<User> callerId);
}
