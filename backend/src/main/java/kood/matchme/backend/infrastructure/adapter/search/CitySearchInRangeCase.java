package kood.matchme.backend.infrastructure.adapter.search;

import java.util.List;

import kood.matchme.backend.infrastructure.adapter.persistence.entity.CityEntity;

public interface CitySearchInRangeCase {

  List<CityEntity> findInRangeKm(double latitude, double longitude,
      double radius);

}
