package kood.matchme.backend.feature.profile.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import kood.matchme.backend.feature.profile.model.Profile;

public interface ProfileRepository extends JpaRepository<Profile, String> {
  Optional<Profile> findByUserId(String userId);
}
