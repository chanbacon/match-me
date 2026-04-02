package kood.matchme.backend.infrastructure.adapter.persistence.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import kood.matchme.backend.infrastructure.adapter.persistence.entity.BioEntity;

public interface BioJpaRepository extends JpaRepository<BioEntity, UUID> {
  Optional<BioEntity> findByUser_Id(UUID userId);
}
