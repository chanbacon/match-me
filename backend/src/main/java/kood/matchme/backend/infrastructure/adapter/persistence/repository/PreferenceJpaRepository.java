package kood.matchme.backend.infrastructure.adapter.persistence.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import kood.matchme.backend.infrastructure.adapter.persistence.entity.PreferenceEntity;

public interface PreferenceJpaRepository extends JpaRepository<PreferenceEntity, UUID> {
  Optional<PreferenceEntity> findByUser_Id(UUID userId);
}
