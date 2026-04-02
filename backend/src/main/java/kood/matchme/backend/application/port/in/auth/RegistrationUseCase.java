package kood.matchme.backend.application.port.in.auth;

import kood.matchme.backend.domain.exception.EmailTaken;
import kood.matchme.backend.domain.model.valueobject.Email;

public interface RegistrationUseCase {
  /**
   * Register a new account using email and password
   * 
   * @param email    email
   * @param password unencrypted password
   * 
   * @throws EmailTaken if another account with same email exists
   */
  void register(Email email, String passwordHash);
}
