package kood.matchme.backend.infrastructure.adapter.persistence.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import kood.matchme.backend.infrastructure.adapter.persistence.entity.AccountEntity;

public interface AccountJpaRepository extends JpaRepository<AccountEntity, UUID> {
  Optional<AccountEntity> findByEmail(String email);

  Optional<AccountEntity> findByUser_Id(UUID id);
}
