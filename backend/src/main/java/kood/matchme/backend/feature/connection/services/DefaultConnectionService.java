package kood.matchme.backend.feature.connection.services;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import kood.matchme.backend.feature.common.exceptions.NoPermissions;
import kood.matchme.backend.feature.common.exceptions.ResourceAlreadyExists;
import kood.matchme.backend.feature.common.exceptions.ResourceNotFound;
import kood.matchme.backend.feature.connection.dto.v1.*;
import kood.matchme.backend.feature.connection.mappers.ConnectionMapper;
import kood.matchme.backend.feature.connection.model.Connection;
import kood.matchme.backend.feature.connection.model.ConnectionInitiator;
import kood.matchme.backend.feature.connection.model.ConnectionStatus;
import kood.matchme.backend.feature.connection.repository.ConnectionRepository;
import kood.matchme.backend.feature.user.model.User;
import kood.matchme.backend.feature.user.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class DefaultConnectionService implements ConnectionService {

  private final UserRepository userRepository;
  private final ConnectionRepository connectionRepository;
  private final ConnectionMapper connectionMapper;

  @Transactional(readOnly = true)
  @Override
  public List<ConnectionGet> getByUserId(String userId) {
    var user = getUser(userId);
    var connections = user.getConnections();
    return connections.stream()
        .map(connectionMapper::get)
        .toList();
  }

  @Transactional
  @Override
  public ConnectionGet getById(String id) {
    var connection = getConnection(id);
    return connectionMapper.get(connection);
  }

  @Transactional
  @Override
  public ConnectionGet create(String userId, ConnectionCreate connectionCreate) {
    var userIsInitiator = connectionCreate.getInitiatorId().equals(userId);
    if (!userIsInitiator)
      throw new NoPermissions("Only initiator can create connection");

    var initiator = userRepository.findById(connectionCreate.getInitiatorId())
        .orElseThrow(() -> new ResourceNotFound("User with initiator id does not exist"));
    var receiver = userRepository.findById(connectionCreate.getReceiverId())
        .orElseThrow(() -> new ResourceNotFound("User with receiver id does not exist"));

    String smallerId;
    String biggerId;
    ConnectionInitiator connectionInitiator;

    if (initiator.getId().compareTo(receiver.getId()) <= 0) {
      smallerId = initiator.getId();
      biggerId = receiver.getId();
      connectionInitiator = ConnectionInitiator.Smaller;
    } else {
      smallerId = receiver.getId();
      biggerId = initiator.getId();
      connectionInitiator = ConnectionInitiator.Bigger;
    }

    var existingConnection = connectionRepository.findByParticipantIds(smallerId, biggerId);
    if (existingConnection.isPresent())
      throw new ResourceAlreadyExists("Connection between these users already exists");

    var connection = new Connection(initiator, receiver, connectionInitiator);
    var saved = connectionRepository.save(connection);
    return connectionMapper.get(saved);
  }

  @Transactional
  @Override
  public ConnectionGet update(String userId, String connectionId, ConnectionUpdate connectionUpdate) {
    var connection = getConnection(connectionId);

    var userIsReceiver = connection.getReceiver().getId().equals(userId);
    if (!userIsReceiver)
      // security flaw?
      throw new NoPermissions("Only receiver can accept or reject connection");

    switch (connectionUpdate.getStatus()) {
      case Accepted:
        connection.setAcceptedAt(Instant.now());
        connection.setRejectedAt(null);
        connection.setStatus(ConnectionStatus.Accepted);
        break;

      case Rejected:
        connection.setAcceptedAt(null);
        connection.setRejectedAt(Instant.now());
        connection.setStatus(ConnectionStatus.Rejected);
        break;

      case Pending:
        break;
    }

    var saved = connectionRepository.save(connection);
    return connectionMapper.get(saved);
  }

  @Transactional
  @Override
  public void delete(String userId, String connectionId) {
    var connection = getConnection(connectionId);

    var userIsReceiver = connection.getReceiver().getId().equals(userId);
    var userIsInitiator = connection.getInitiator().getId().equals(userId);

    if (!userIsInitiator && !userIsReceiver)
      // security flaw?
      throw new NoPermissions("Only participant of connection can remove it");

    connectionRepository.deleteById(connectionId);
  }

  private User getUser(String id) {
    return userRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFound("User does not exist"));
  }

  private Connection getConnection(String id) {
    return connectionRepository.findById(id)
        .orElseThrow(() -> new ResourceNotFound("Connection does not exist"));
  }

}
