package kood.matchme.backend.infrastructure.adapter.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import kood.matchme.backend.application.port.out.ConnectionRepositoryPort;
import kood.matchme.backend.domain.model.Connection;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.infrastructure.adapter.persistence.repository.ConnectionJpaRepository;
import kood.matchme.backend.infrastructure.mapper.domain.ConnectionMapper;

@Service
@RequiredArgsConstructor
public class ConnectionRepositoryAdapter implements ConnectionRepositoryPort {

  private final ConnectionJpaRepository connectionRepository;
  private final ConnectionMapper mapper;

  @Override
  @Transactional
  public void save(Connection connection) {
    var entity = mapper.toEntity(connection);
    connectionRepository.save(entity);
  }

  @Override
  @Transactional
  public void saveAll(List<Connection> connections) {
    var entities = connections.stream()
        .map(mapper::toEntity)
        .toList();
    connectionRepository.saveAll(entities);
  }

  @Override
  @Transactional(readOnly = true)
  public List<Connection> findByUserId(Id<User> userId) {
    return connectionRepository.findByParticipantId(userId.id())
        .parallelStream()
        .map(mapper::toDomain)
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<Connection> findByParticipantIds(Id<User> firstId, Id<User> secondId) {
    var firstStr = firstId.id().toString();
    var secondStr = secondId.id().toString();

    var connections = firstStr.compareTo(secondStr) < 0
        ? connectionRepository.findByParticipantIds(firstId.id(), secondId.id())
        : connectionRepository.findByParticipantIds(secondId.id(), firstId.id());

    return connections.map(mapper::toDomain);
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<Connection> findById(Id<Connection> id) {
    return connectionRepository.findById(id.id())
        .map(mapper::toDomain);
  }

  @Override
  @Transactional(readOnly = true)
  public Optional<Connection> findByInitiatorAndReceiver(Id<User> initiatorId, Id<User> receiverId) {
    var connection = connectionRepository.findByInitiatorAndReceiverIds(initiatorId.id(), receiverId.id());
    return connection.map(mapper::toDomain);
  }

}
