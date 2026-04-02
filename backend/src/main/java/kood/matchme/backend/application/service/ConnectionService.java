package kood.matchme.backend.application.service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import kood.matchme.backend.application.port.in.connection.FriendsQueryUseCase;
import kood.matchme.backend.application.port.in.connection.FriendsRequestUseCase;
import kood.matchme.backend.application.port.in.connection.FriendsUpdateUseCase;
import kood.matchme.backend.application.port.out.ConnectionRepositoryPort;
import kood.matchme.backend.application.port.out.UserRepositoryPort;
import kood.matchme.backend.application.port.out.auth.AuthenticationPort;
import kood.matchme.backend.domain.exception.AccessDenied;
import kood.matchme.backend.domain.exception.AlreadyExists;
import kood.matchme.backend.domain.exception.NotFound;
import kood.matchme.backend.domain.model.Connection;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.enums.ConnectionStatus;
import kood.matchme.backend.domain.model.valueobject.Id;

@DomainService
@RequiredArgsConstructor
public class ConnectionService implements FriendsRequestUseCase, FriendsUpdateUseCase, FriendsQueryUseCase {

  private final AuthenticationPort authPort;
  private final ConnectionRepositoryPort connectionRepository;
  private final UserRepositoryPort userRepository;

  @Override
  public Connection create(Connection.New newConnection) {
    var initiatorId = authPort.getContext().id();
    var receiverId = newConnection.receiverId();

    var receiverExists = userRepository.findById(receiverId).isPresent();
    if (!receiverExists)
      throw new NotFound("User");

    var existing = connectionRepository.findByInitiatorAndReceiver(initiatorId, receiverId);
    if (existing.isPresent())
      throw new AlreadyExists("Connection");

    var connection = new Connection(
        Id.random(),
        initiatorId,
        receiverId,
        ConnectionStatus.Pending,
        Instant.now(),
        Optional.empty(),
        Optional.empty());

    connectionRepository.save(connection);
    return connection;
  }

  @Override
  public Connection update(Id<Connection> connectionId, Connection.Partial connectionUpdate) {
    var connection = byId(connectionId)
        .orElseThrow(() -> new NotFound("Connection"));
    var userId = authPort.getContext().id();
    var initiatorId = connection.initiatorId();
    var receiverId = connection.receiverId();

    // initiator cannot change connection, only delete it
    if (userId.equals(initiatorId))
      return connection;

    // only receiver can change connection
    if (!userId.equals(receiverId))
      throw new AccessDenied();

    var status = connectionUpdate.status()
        .filter(s -> s == ConnectionStatus.Accepted
            || s == ConnectionStatus.Rejected)
        .orElseThrow(AccessDenied::new);

    var acceptedAt = switch (status) {
      case Accepted -> Optional.of(Instant.now());
      default -> connection.acceptedAt();
    };

    var rejectedAt = switch (status) {
      case Rejected -> Optional.of(Instant.now());
      default -> connection.rejectedAt();
    };

    var newConnection = new Connection(
        connection.id(),
        connection.initiatorId(),
        connection.receiverId(),
        status,
        connection.initiatedAt(),
        acceptedAt,
        rejectedAt);

    connectionRepository.save(newConnection);
    return newConnection;
  }

  @Override
  public List<Connection> all() {
    var userId = authPort.getContext().id();
    return connectionRepository.findByUserId(userId);
  }

  @Override
  public Optional<Connection> byId(Id<Connection> id) {
    var userId = authPort.getContext().id();

    return connectionRepository.findById(id)
        .filter(conn -> userId.equals(conn.initiatorId())
            || userId.equals(conn.receiverId()));
  }

  @Override
  public Optional<Connection> between(Id<User> firstId, Id<User> secondId) {
    return connectionRepository.findByParticipantIds(firstId, secondId);
  }

}
