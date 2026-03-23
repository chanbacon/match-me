package kood.matchme.backend.feature.preference.services;

import kood.matchme.backend.feature.common.exceptions.ResourceAlreadyExists;
import kood.matchme.backend.feature.common.exceptions.ResourceNotFound;
import kood.matchme.backend.feature.preference.dto.v1.PreferenceCreate;
import kood.matchme.backend.feature.preference.dto.v1.PreferenceGet;
import kood.matchme.backend.feature.preference.dto.v1.PreferenceUpdate;

public interface PreferenceService {
  /**
   * Finds preference belonging to user with given id
   * 
   * @throws ResourceNotFound if user with given id was not found or does not
   *                          have assosiated preference
   */
  PreferenceGet getByUserId(String userId);

  /**
   * Creates new preference and assigns it to user with given id
   * 
   * @throws ResourceAlreadyExists if user with given id already has preference
   */
  PreferenceGet create(String userId, PreferenceCreate preferenceCreate);

  /**
   * Creates new preference and assigns it to user with given id
   * 
   * @throws ResourceNotFound if user with given id was not found
   */
  PreferenceGet replace(String userId, PreferenceCreate preferenceCreate);

  /**
   * Partially updates preference of user with given id, ignoring null fields
   * 
   * @throws ResourceNotFound if user with given id was not found
   */
  PreferenceGet update(String userId, PreferenceUpdate preferenceUpdate);
}
