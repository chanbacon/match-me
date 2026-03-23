package kood.matchme.backend.feature.city.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import kood.matchme.backend.feature.city.model.City;

public interface CityRepository extends JpaRepository<City, String> {
  List<City> findByNameContainingIgnoreCaseOrderByNameAsc(String name);

  Optional<City> findByName(String name);
}
