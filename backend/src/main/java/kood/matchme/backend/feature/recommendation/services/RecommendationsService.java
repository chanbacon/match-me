package kood.matchme.backend.feature.recommendation.services;

import java.util.List;

import kood.matchme.backend.feature.common.exceptions.ResourceNotFound;

/**
 * Service that provides recommendations for users
 */
public interface RecommendationsService {
  
  /**
   * Returns list of recommended user ids for given user
   * 
   * @throws ResourceNotFound if user with given id does not exist
   */
  public List<String> getRecommendations(String userId);

}
