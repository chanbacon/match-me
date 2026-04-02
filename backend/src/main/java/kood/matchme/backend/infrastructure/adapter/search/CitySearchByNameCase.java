package kood.matchme.backend.infrastructure.adapter.search;

import java.util.List;

import kood.matchme.backend.infrastructure.adapter.persistence.entity.CityEntity;

public interface CitySearchByNameCase {

  List<CityEntity> findByName(String name);

}
