package kood.matchme.backend.application.port.in.userdata;

import kood.matchme.backend.domain.model.Preference;

public interface PreferenceUseCase {
  /**
   * Returns authenticated user's preference
   */
  Preference get();

  /**
   * Creates a new preference for authenticated user
   * 
   * @throws AlreadyExists if user already has preference
   */
  Preference create(Preference.New newPreference);

  /**
   * Replaces authenticated user's preference with a new one or creates it if it
   * does not exist
   */
  Preference replace(Preference.New newPreference);

  /**
   * Update authenticated user's preference
   */
  Preference update(Preference.Partial partialPreference);
}
