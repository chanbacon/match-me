package kood.matchme.backend.application.port.in.userdata;

import kood.matchme.backend.domain.model.Profile;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;

public interface ProfileUseCase {
  /**
   * Returns authenticated user's profile
   */
  Profile get(Id<User> callerId);

  /**
   * Returns user's profile
   * 
   * @throws AccessDenied if user is not recommended or connected with
   *                      authenticated user
   */
  Profile get(Id<User> callerId, Id<User> userId);

  /**
   * Creates a new profile for authenticated user
   * 
   * @throws AlreadyExists if user already has profile
   */
  Profile create(Id<User> callerId, Profile.New newProfile);

  /**
   * Replaces authenticated user's profile with a new one or creates it if it does
   * not exist
   */
  Profile replace(Id<User> callerId, Profile.New newProfile);

  /**
   * Update authenticated user's profile
   */
  Profile update(Id<User> callerId, Profile.Partial partialProfile);
}
