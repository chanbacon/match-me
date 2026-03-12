package kood.matchme.backend.feature.bio.dto.v1;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.*;
import lombok.*;

import kood.matchme.backend.feature.bio.model.*;
import kood.matchme.backend.feature.city.model.City;
import kood.matchme.backend.feature.common.annotations.EnumValue;

/**
 * DTO for POST/PUT requests
 */
@Data
public class BioGet {
  @NonNull
  @NotNull
  String id;

  @NonNull
  @NotNull
  @EnumValue(Gender.class)
  String gender;

  @NonNull
  @NotNull
  @EnumValue(Role.class)
  String role;

  @NonNull
  @NotNull
  @EnumValue(MusicGenre.class)
  String musicGenre;

  @NonNull
  @NotNull
  @EnumValue(TravelPattern.class)
  String travelPattern;

  @NonNull
  @NotNull
  @Min(0)
  @Max(7)
  Integer talkativeLevel;

  @NonNull
  @NotNull
  @Pattern(regexp = City.GEO_COORD_REGEXP)
  String latitude;

  @NonNull
  @NotNull
  @Pattern(regexp = City.GEO_COORD_REGEXP)
  String longitude;

  @Setter(AccessLevel.PROTECTED)
  @NonNull
  @NotNull
  List<String> cities = new ArrayList<>();
}
