package kood.matchme.backend.infrastructure.adapter.persistence.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import kood.matchme.backend.infrastructure.adapter.persistence.entity.ProfileEntity;

public interface ProfileJpaRepository extends JpaRepository<ProfileEntity, UUID> {
  Optional<ProfileEntity> findByUser_Id(UUID userId);
}
