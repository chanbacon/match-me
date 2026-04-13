package kood.matchme.backend.application.port.out.auth;

import java.net.URI;
import java.util.List;

import kood.matchme.backend.domain.model.Account;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Email;

public interface RegisterPort {
  /**
   * Registers a new account with default user information
   */
  void save(Account account, User user);

  /**
   * Registers new accounts with default user information
   */
  void saveAll(List<Account> accounts, List<User> users);


  /**
   * Returns whether user with this email is already registered
   */
  boolean isEmailAvailable(Email email);

  /**
   * Returs path to default profile picture
   */
  URI defaultPictureUri();
}
