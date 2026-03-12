package kood.matchme.backend.feature.city.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import kood.matchme.backend.feature.city.model.City;

public interface CityRepository extends JpaRepository<City, String> {
  
}
