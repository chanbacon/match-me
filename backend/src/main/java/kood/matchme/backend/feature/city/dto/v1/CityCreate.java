package kood.matchme.backend.feature.city.dto.v1;

import java.math.BigDecimal;

import jakarta.validation.constraints.*;
import lombok.*;

import kood.matchme.backend.feature.city.model.City;

@Data
public class CityCreate {
  public CityCreate(String name, double latitude, double longitude) {
    this.name = name;
    this.latitude = BigDecimal.valueOf(latitude);
    this.longitude = BigDecimal.valueOf(longitude);
  }

  @NonNull
  @NotBlank
  private String name;

  @NonNull
  @NotNull
  @Min(City.LATITUDE_MIN)
  @Max(City.LATITUDE_MAX)
  private BigDecimal latitude;

  @NonNull
  @NotNull
  @Min(City.LONGITUDE_MIN)
  @Max(City.LONGITUDE_MAX)
  private BigDecimal longitude;
}
