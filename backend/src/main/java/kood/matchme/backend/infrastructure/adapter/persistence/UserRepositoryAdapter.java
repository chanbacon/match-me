package kood.matchme.backend.infrastructure.adapter.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import kood.matchme.backend.application.port.out.UserRepositoryPort;
import kood.matchme.backend.domain.model.*;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.infrastructure.adapter.persistence.repository.UserJpaRepository;
import kood.matchme.backend.infrastructure.mapper.domain.UserMapper;

@Service
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserRepositoryPort {

  private final UserJpaRepository userRepository;
  private final UserMapper mapper;

  @Override
  @Transactional(readOnly = true)
  public Optional<User> findById(Id<User> userId) {
    return userRepository.findById(userId.id())
        .map(mapper::toDomain);
  }

  @Override
  @Transactional(readOnly = true)
  public List<User> findAll() {
    return userRepository.findAll().parallelStream()
        .map(mapper::toDomain)
        .toList();
  }

  @Override
  @Transactional(readOnly = true)
  public List<Id<User>> findAllIds() {
    return userRepository.findAllIds().parallelStream()
      .map(mapper::toId)
      .toList();
  }

  @Override
  public List<Id<User>> findAllNotConnected(Id<User> userId) {
    return userRepository.findAllNotConnected(userId.id()).parallelStream()
        .map(mapper::toId)
        .toList();
  }

  @Override
  @Transactional
  public void save(User user) {
    var entity = mapper.toEntity(user);
    userRepository.save(entity);
  }

  @Override
  @Transactional
  public void deleteAll() {
    userRepository.deleteAll();
  }

}
