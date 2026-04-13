package kood.matchme.backend.application.port.in.userdata;

import kood.matchme.backend.domain.exception.AlreadyExists;
import kood.matchme.backend.domain.model.Preference;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;

public interface PreferenceUseCase {
  /**
   * Returns authenticated user's preference
   */
  Preference get(Id<User> callerId);

  /**
   * Creates a new preference for authenticated user
   * 
   * @throws AlreadyExists if user already has preference
   */
  Preference create(Id<User> callerId, Preference.New newPreference);

  /**
   * Replaces authenticated user's preference with a new one or creates it if it
   * does not exist
   */
  Preference replace(Id<User> callerId, Preference.New newPreference);

  /**
   * Update authenticated user's preference
   */
  Preference update(Id<User> callerId, Preference.Partial partialPreference);
}
