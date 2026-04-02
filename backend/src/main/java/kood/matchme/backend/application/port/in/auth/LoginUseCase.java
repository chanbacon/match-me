package kood.matchme.backend.application.port.in.auth;

import kood.matchme.backend.domain.exception.InvalidCredentials;
import kood.matchme.backend.domain.model.valueobject.Email;

public interface LoginUseCase {
  /**
   * Logs into account using email and password
   * 
   * @param email    email
   * @param password unencrytped password
   * @throws InvalidCredentials if no account was found with provided
   *                            email or passwords do not match
   */
  String login(Email email, String password);
}