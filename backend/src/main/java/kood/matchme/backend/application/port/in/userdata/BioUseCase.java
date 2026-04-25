package kood.matchme.backend.application.port.in.userdata;

import kood.matchme.backend.domain.exception.AlreadyExists;
import kood.matchme.backend.domain.model.Bio;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.view.BioView;

public interface BioUseCase {
  /**
   * Returns authenticated user's bio
   */
  BioView get(Id<User> callerId, Id<User> userId);

  /**
   * Creates a new bio for authenticated user
   * 
   * @throws AlreadyExists if user already has bio
   */
  BioView create(Id<User> callerId, Bio.New newBio);

  /**
   * Replaces authenticated user's bio with a new one or creates it if it does
   * not exist
   */
  BioView replace(Id<User> callerId, Bio.New newBio);

  /**
   * Update authenticated user's bio
   */
  BioView update(Id<User> callerId, Bio.Partial partialBio);
}
