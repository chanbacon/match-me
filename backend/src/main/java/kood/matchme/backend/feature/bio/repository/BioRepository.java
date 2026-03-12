package kood.matchme.backend.feature.bio.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import kood.matchme.backend.feature.bio.model.Bio;

public interface BioRepository extends JpaRepository<Bio, String> {
  Optional<Bio> findByUserId(String userId);
}
