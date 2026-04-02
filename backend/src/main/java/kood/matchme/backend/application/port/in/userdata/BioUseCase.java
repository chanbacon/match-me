package kood.matchme.backend.application.port.in.userdata;

import kood.matchme.backend.domain.exception.AlreadyExists;
import kood.matchme.backend.domain.model.Bio;
import kood.matchme.backend.domain.model.view.BioView;

public interface BioUseCase {
  /**
   * Returns authenticated user's bio
   */
  BioView get();

  /**
   * Creates a new bio for authenticated user
   * 
   * @throws AlreadyExists if user already has bio
   */
  BioView create(Bio.New newBio);

  /**
   * Replaces authenticated user's bio with a new one or creates it if it does
   * not exist
   */
  BioView replace(Bio.New newBio);

  /**
   * Update authenticated user's bio
   */
  BioView update(Bio.Partial partialBio);
}
