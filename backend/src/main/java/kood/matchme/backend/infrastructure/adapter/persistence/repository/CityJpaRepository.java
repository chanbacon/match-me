package kood.matchme.backend.infrastructure.adapter.persistence.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import kood.matchme.backend.infrastructure.adapter.persistence.entity.CityEntity;

public interface CityJpaRepository extends JpaRepository<CityEntity, UUID> {
  List<CityEntity> findByNameContainingIgnoreCaseOrderByNameAsc(String name);

  Optional<CityEntity> findByName(String name);

  List<CityEntity> findByBios_User_Id(UUID string);

  @Query(value = """
      WITH distances AS (
          SELECT id, name, latitude, longitude, (
              6371 * ACOS(
                  COS(RADIANS(:lat)) * COS(RADIANS(latitude)) *
                  COS(RADIANS(longitude) - RADIANS(:lon)) +
                  SIN(RADIANS(:lat)) * SIN(RADIANS(latitude))
              )
          ) AS distance
          FROM cities
      )
      SELECT * FROM distances
      WHERE distance <= :radiusKm
      ORDER BY distance ASC
      """, nativeQuery = true)
  List<CityEntity> findInRangeKm(double lat, double lon, double radiusKm);
}
