package kood.matchme.backend.infrastructure.adapter.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import lombok.RequiredArgsConstructor;
import kood.matchme.backend.application.port.out.UserDataRepositoryPort;
import kood.matchme.backend.domain.model.Preference;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.infrastructure.adapter.persistence.repository.PreferenceJpaRepository;
import kood.matchme.backend.infrastructure.mapper.domain.PreferenceMapper;

@Service
@RequiredArgsConstructor
public class PreferenceRepositoryAdapter implements UserDataRepositoryPort<Preference> {

  private final PreferenceJpaRepository repository;
  private final PreferenceMapper mapper;

  @Override
  @Transactional(readOnly = true)
  public Optional<Preference> findByUserId(Id<User> userId) {
    return repository.findByUser_Id(userId.id())
        .map(mapper::toDomain);
  }

  @Override
  @Transactional
  public void save(Preference data) {
    var entity = mapper.toEntity(data);
    repository.save(entity);
  }

  @Override
  @Transactional
  public void saveAll(List<Preference> data) {
    var entities = data.parallelStream().map(mapper::toEntity).toList();
    repository.saveAll(entities);
  }

}
