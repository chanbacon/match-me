package kood.matchme.backend.feature.bio.dto.v1;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.*;
import lombok.*;
import kood.matchme.backend.feature.bio.model.Bio;
import kood.matchme.backend.feature.bio.model.Gender;
import kood.matchme.backend.feature.bio.model.MusicGenre;
import kood.matchme.backend.feature.bio.model.Role;
import kood.matchme.backend.feature.bio.model.TravelPattern;
import kood.matchme.backend.feature.city.model.City;
import kood.matchme.backend.feature.common.annotations.EnumValue;

/**
 * DTO for POST/PUT requests
 */
@Data
public class BioCreate {
  @NonNull
  @NotNull
  @EnumValue(Gender.class)
  private String gender;

  @NonNull
  @NotNull
  @EnumValue(Role.class)
  private String role;

  @NonNull
  @NotNull
  private List<@EnumValue(MusicGenre.class) String> musicGenres = new ArrayList<>();

  @NonNull
  @NotNull
  private List<@EnumValue(TravelPattern.class) String> travelPatterns = new ArrayList<>();

  @NonNull
  @NotNull
  @Min(Bio.MIN_TALKATIVE_LEVEL)
  @Max(Bio.MAX_TALKATIVE_LEVEL)
  private Integer talkativeLevel;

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

  @Setter(AccessLevel.PROTECTED)
  @NonNull
  @NotNull
  private List<String> cities = new ArrayList<>();
}
