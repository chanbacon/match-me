package kood.matchme.backend.feature.bio.dto.v1;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.constraints.*;
import lombok.*;

import kood.matchme.backend.feature.bio.model.*;
import kood.matchme.backend.feature.city.model.City;
import kood.matchme.backend.feature.common.annotations.EnumValue;

/**
 * DTO for PATCH requests
 */
@Data
public class BioUpdate {
  @EnumValue(Gender.class)
  private String gender;

  @EnumValue(Role.class)
  private String role;

  private List<@EnumValue(MusicGenre.class) String> musicGenres;
  private List<@EnumValue(TravelPattern.class) String> travelPatterns;

  @Min(Bio.MIN_TALKATIVE_LEVEL)
  @Max(Bio.MAX_TALKATIVE_LEVEL)
  private Integer talkativeLevel;

  @Min(City.LATITUDE_MIN)
  @Max(City.LATITUDE_MAX)
  private BigDecimal latitude;

  @Min(City.LONGITUDE_MIN)
  @Max(City.LONGITUDE_MAX)
  private BigDecimal longitude;

  private List<String> cities;
}
