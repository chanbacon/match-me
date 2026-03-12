package kood.matchme.backend.feature.profile.services;

import kood.matchme.backend.feature.common.exceptions.ResourceAlreadyExists;
import kood.matchme.backend.feature.common.exceptions.ResourceNotFound;
import kood.matchme.backend.feature.profile.dto.v1.ProfileCreate;
import kood.matchme.backend.feature.profile.dto.v1.ProfileGet;
import kood.matchme.backend.feature.profile.dto.v1.ProfileUpdate;

/**
 * Service that manages user profiles
 */
public interface ProfileService {
  /**
   * Finds profile belonging to user with given id
   * 
   * @throws ResourceNotFound if user with given id was not found or does not
   *                          have assosiated profile
   */
  ProfileGet getByUserId(String userId);

  /**
   * Creates new profile and assigns it to user with given id
   * 
   * @throws ResourceAlreadyExists if user with given id already has profile
   */
  ProfileGet create(String userId, ProfileCreate profileCreate);

  /**
   * Creates new profile and assigns it to user with given id
   * 
   * @throws ResourceNotFound if user with given id was not found
   */
  ProfileGet replace(String userId, ProfileCreate profileCreate);

  /**
   * Partially updates profile of user with given id, ignoring null fields
   * 
   * * @throws ResourceNotFound if user with given id was not found
   */
  ProfileGet update(String userId, ProfileUpdate profileUpdate);
}
