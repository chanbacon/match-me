package kood.matchme.backend.feature.connection.services;

import java.util.List;

import kood.matchme.backend.feature.common.exceptions.NoPermissions;
import kood.matchme.backend.feature.common.exceptions.ResourceNotFound;
import kood.matchme.backend.feature.connection.dto.v1.ConnectionCreate;
import kood.matchme.backend.feature.connection.dto.v1.ConnectionGet;
import kood.matchme.backend.feature.connection.dto.v1.ConnectionUpdate;

/**
 * Service that manages user connections
 */
public interface ConnectionService {
  /**
   * Returns all connections in which user with given id is either initiator or
   * receiver
   * 
   * @throws ResourceNotFound if user with given id does not exist
   */
  public List<ConnectionGet> getByUserId(String userId);

  /**
   * Finds connection by its id
   * 
   * @throws ResourceNotFound if connection with given id does not exist
   */
  public ConnectionGet getById(String id);

  /**
   * Creates new connection between two users and sets status to pending
   * 
   * @throws ResourceNotFound if initiator or receiver with given id does
   *                          not exist
   */
  public ConnectionGet create(String userId, ConnectionCreate connectionCreate);

  /**
   * Updates status of connection
   * 
   * @throws ResourceNotFound if user or connection with given id does not exist
   * @throws NoPermissions    if user tries to update connection of which he is
   *                          not part of
   */
  public ConnectionGet update(String userId, String connectionId, ConnectionUpdate connectionUpdate);

  /**
   * Removes connections between users
   * 
   * @throws ResourceNotFound if user or connection with given id does not exist
   * @throws NoPermissions    if user is not participant of the connection
   */
  public void delete(String userId, String connectionId);
}
