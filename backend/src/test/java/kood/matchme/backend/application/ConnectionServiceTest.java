package kood.matchme.backend.application;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import kood.matchme.backend.TestFixtures;
import kood.matchme.backend.application.port.out.ConnectionRepositoryPort;
import kood.matchme.backend.application.port.out.UserRepositoryPort;
import kood.matchme.backend.application.service.ConnectionService;
import kood.matchme.backend.domain.exception.AlreadyExists;
import kood.matchme.backend.domain.exception.NotFound;
import kood.matchme.backend.domain.model.Connection;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.enums.ConnectionStatus;
import kood.matchme.backend.domain.model.valueobject.Id;

@ExtendWith(MockitoExtension.class)
public class ConnectionServiceTest {

  @Mock
  ConnectionRepositoryPort connectionRepo;
  @Mock
  UserRepositoryPort userRepo;

  @InjectMocks
  ConnectionService service;

  @Test
  void create_whenNotConnected_ok() {
    var first = TestFixtures.user("First");
    var second = TestFixtures.user("Second");
    var newConnection = new Connection.New(second.id());

    when(userRepo.findById(second.id()))
        .thenReturn(Optional.of(second));

    var connection = assertDoesNotThrow(() -> {
      return service.create(first.id(), newConnection);
    });

    assertEquals(first.id(), connection.initiatorId());
    assertEquals(second.id(), connection.receiverId());
    assertEquals(ConnectionStatus.Pending, connection.status());
    assertEquals(true, connection.acceptedAt().isEmpty());
    assertEquals(true, connection.rejectedAt().isEmpty());
  }

  @Test
  void create_whenConnectionExists_throwsAlreadyExists() {
    var first = TestFixtures.user("First");
    var second = TestFixtures.user("Second");
    var newConnection = new Connection.New(second.id());
    var existingConnection = TestFixtures.connection(first.id(), second.id(), ConnectionStatus.Pending);

    when(userRepo.findById(second.id()))
        .thenReturn(Optional.of(second));
    when(connectionRepo.findByInitiatorAndReceiver(first.id(), second.id()))
        .thenReturn(Optional.of(existingConnection));

    assertThrows(AlreadyExists.class, () -> {
      service.create(first.id(), newConnection);
    });
  }

  @Test
  void create_whenUserDoesNotExist_throwsNotFound() {
    var first = TestFixtures.user("First");
    var secondId = Id.<User>random();
    var newConnection = new Connection.New(secondId);

    when(userRepo.findById(secondId))
        .thenReturn(Optional.empty());

    assertThrows(NotFound.class, () -> {
      service.create(first.id(), newConnection);
    });
  }

  @Test
  void byId_whenUserIsInitiator_ok() {
    var first = TestFixtures.user("First");
    var connection = TestFixtures.connection(first.id(), Id.random(),
        ConnectionStatus.Accepted);

    when(connectionRepo.findById(connection.id()))
        .thenReturn(Optional.of(connection));

    var result = assertDoesNotThrow(() -> {
      return service.byId(first.id(), connection.id());
    });

    assertEquals(true, result.isPresent());
    assertEquals(connection.id(), result.get().id());
    assertEquals(connection.initiatorId(), first.id());
  }

  @Test
  void byId_whenUserIsReceiver_ok() {
    var first = TestFixtures.user("First");
    var connection = TestFixtures.connection(Id.random(), first.id(),
        ConnectionStatus.Accepted);

    when(connectionRepo.findById(connection.id()))
        .thenReturn(Optional.of(connection));

    var result = assertDoesNotThrow(() -> {
      return service.byId(first.id(), connection.id());
    });

    assertEquals(true, result.isPresent());
    assertEquals(connection.id(), result.get().id());
    assertEquals(connection.receiverId(), first.id());
  }

  @Test
  void byId_whenUserIsNotParticipant_returnsNothing() {
    var first = TestFixtures.user("First");

    var connection = TestFixtures.connection(Id.random(), Id.random(), ConnectionStatus.Pending);

    when(connectionRepo.findById(connection.id()))
        .thenReturn(Optional.of(connection));

    var result = assertDoesNotThrow(() -> {
      return service.byId(first.id(), connection.id());
    });

    assertEquals(true, result.isEmpty());
  }

  @Test
  void update_whenAcceptedConnectionDisconnectedByInitiator_ok() {
    var initiator = TestFixtures.user("First");
    var receiver = TestFixtures.user("Second");
    var connection = TestFixtures.connection(initiator.id(), receiver.id(), ConnectionStatus.Accepted);
    var update = new Connection.Partial(Optional.of(ConnectionStatus.Disconnected));

    when(connectionRepo.findById(connection.id()))
        .thenReturn(Optional.of(connection));

    var result = assertDoesNotThrow(() -> service.update(initiator.id(), connection.id(), update));

    assertEquals(ConnectionStatus.Disconnected, result.status());
    assertEquals(connection.acceptedAt(), result.acceptedAt());
    assertEquals(connection.rejectedAt(), result.rejectedAt());
    verify(connectionRepo).save(result);
  }

  @Test
  void update_whenAcceptedConnectionDisconnectedByReceiver_ok() {
    var initiator = TestFixtures.user("First");
    var receiver = TestFixtures.user("Second");
    var connection = TestFixtures.connection(initiator.id(), receiver.id(), ConnectionStatus.Accepted);
    var update = new Connection.Partial(Optional.of(ConnectionStatus.Disconnected));

    when(connectionRepo.findById(connection.id()))
        .thenReturn(Optional.of(connection));

    var result = assertDoesNotThrow(() -> service.update(receiver.id(), connection.id(), update));

    assertEquals(ConnectionStatus.Disconnected, result.status());
    verify(connectionRepo).save(result);
  }

  @Test
  void update_whenPendingConnectionDisconnected_throwsAccessDenied() {
    var initiator = TestFixtures.user("First");
    var receiver = TestFixtures.user("Second");
    var connection = TestFixtures.connection(initiator.id(), receiver.id(), ConnectionStatus.Pending);
    var update = new Connection.Partial(Optional.of(ConnectionStatus.Disconnected));

    when(connectionRepo.findById(connection.id()))
        .thenReturn(Optional.of(connection));

    assertThrows(kood.matchme.backend.domain.exception.AccessDenied.class,
        () -> service.update(receiver.id(), connection.id(), update));
  }

}
