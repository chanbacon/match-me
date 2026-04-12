package kood.matchme.backend.infrastructure.adapter.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import kood.matchme.backend.application.port.out.UserDataRepositoryPort;
import kood.matchme.backend.domain.model.Bio;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.infrastructure.adapter.persistence.repository.BioJpaRepository;
import kood.matchme.backend.infrastructure.mapper.domain.BioMapper;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class BioRepositoryAdapter implements UserDataRepositoryPort<Bio> {

  private final BioJpaRepository repository;
  private final BioMapper mapper;

  @Override
  @Transactional(readOnly = true)
  public Optional<Bio> findByUserId(Id<User> userId) {
    return repository.findByUser_Id(userId.id())
        .map(mapper::toDomain);
  }

  @Override
  @Transactional
  public void save(Bio bio) {
    var entity = mapper.toEntity(bio);
    repository.save(entity);
  }

  @Override
  @Transactional
  public void saveAll(List<Bio> data) {
    var entities = data.parallelStream().map(mapper::toEntity).toList();
    repository.saveAll(entities);
  }

}
