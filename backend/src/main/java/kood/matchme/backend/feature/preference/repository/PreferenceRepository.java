package kood.matchme.backend.feature.preference.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import kood.matchme.backend.feature.preference.model.Preference;

public interface PreferenceRepository extends JpaRepository<Preference, String> {
  
}
