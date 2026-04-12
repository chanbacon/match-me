package kood.matchme.backend.infrastructure.adapter.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import kood.matchme.backend.application.port.out.UserDataRepositoryPort;
import kood.matchme.backend.domain.model.Profile;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.infrastructure.adapter.persistence.repository.ProfileJpaRepository;
import kood.matchme.backend.infrastructure.mapper.domain.ProfileMapper;

@Service
@RequiredArgsConstructor
public class ProfileRepositoryAdapter implements UserDataRepositoryPort<Profile> {

  private final ProfileJpaRepository repository;
  private final ProfileMapper mapper;

  @Override
  @Transactional(readOnly = true)
  public Optional<Profile> findByUserId(Id<User> userId) {
    return repository.findByUser_Id(userId.id())
        .map(mapper::toDomain);
  }

  @Override
  @Transactional
  public void save(Profile data) {
    var entity = mapper.toEntity(data);
    repository.save(entity);
  }

  @Override
  @Transactional
  public void saveAll(List<Profile> data) {
    var entities = data.parallelStream().map(mapper::toEntity).toList();
    repository.saveAll(entities);
  }

}
