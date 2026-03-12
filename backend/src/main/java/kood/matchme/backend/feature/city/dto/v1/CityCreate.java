package kood.matchme.backend.feature.city.dto.v1;

import jakarta.validation.constraints.*;
import lombok.*;

import kood.matchme.backend.feature.city.model.City;

@Getter
public class CityCreate {
  @NotBlank
  String name;

  @Pattern(regexp = City.GEO_COORD_REGEXP)
  @NotBlank
  String latitude;

  @Pattern(regexp = City.GEO_COORD_REGEXP)
  @NotBlank
  String longtitude;
}
