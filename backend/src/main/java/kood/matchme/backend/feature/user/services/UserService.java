package kood.matchme.backend.feature.user.services;

import kood.matchme.backend.feature.common.exceptions.ResourceNotFound;
import kood.matchme.backend.feature.user.dto.UserGet;
import kood.matchme.backend.feature.user.exceptions.EmailTakenException;

/**
 * Service that manages users
 */
public interface UserService {
  /**
   * Creates a new user record with given email and hashed password
   * 
   * @throws EmailTakenException if there is already a user with provided email
   */
  UserGet create(String email, String passwordHash) throws EmailTakenException;

  /**
   * Finds user by their id
   * 
   * @throws ResourceNotFound if user with given id does not exist
   */
  UserGet getById(String id);
}
