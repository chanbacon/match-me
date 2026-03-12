package kood.matchme.backend.feature.bio.services;

import kood.matchme.backend.feature.common.exceptions.ResourceAlreadyExists;
import kood.matchme.backend.feature.common.exceptions.ResourceNotFound;
import kood.matchme.backend.feature.bio.dto.v1.BioCreate;
import kood.matchme.backend.feature.bio.dto.v1.BioGet;
import kood.matchme.backend.feature.bio.dto.v1.BioUpdate;

/**
 * Service that manages user bios
 */
public interface BioService {
  /**
   * Finds bio belonging to user with given id
   * 
   * @throws ResourceNotFound if user with given id was not found or does not
   *                          have assosiated bio
   */
  BioGet getByUserId(String userId);

  /**
   * Creates new bio and assigns it to user with given id
   * 
   * @throws ResourceAlreadyExists if user with given id already has bio
   */
  BioGet create(String userId, BioCreate bioCreate);

  /**
   * Creates new bio and assigns it to user with given id
   * 
   * @throws ResourceNotFound if user with given id was not found
   */
  BioGet replace(String userId, BioCreate bioCreate);

  /**
   * Partially updates bio of user with given id, ignoring null fields
   * 
   * * @throws ResourceNotFound if user with given id was not found
   */
  BioGet update(String userId, BioUpdate bioUpdate);
}
