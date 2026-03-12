package kood.matchme.backend.feature.auth.services;

import kood.matchme.backend.feature.auth.dto.v1.AuthResponse;
import kood.matchme.backend.feature.auth.exceptions.InvalidCredentialsException;
import kood.matchme.backend.feature.user.exceptions.EmailTakenException;

/**
 * Handles user authentication
 */
public interface AuthService {
  /**
   * Register a new user using their email and password
   * 
   * @param email    user's email
   * @param password desired password (raw)
   * 
   * @throws EmailTakenException if another user with same email exists
   */
  void register(String email, String password) throws EmailTakenException;

  /**
   * Logs in a user using their email and password
   * 
   * @param email    user's email
   * @param password user's password
   * @throws InvalidCredentialsException if no user was found with provided
   *                                     email or passwords do not match
   */
  AuthResponse login(String email, String password) throws InvalidCredentialsException;
}
