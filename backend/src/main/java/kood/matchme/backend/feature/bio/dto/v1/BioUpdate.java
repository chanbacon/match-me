package kood.matchme.backend.feature.bio.dto.v1;

import java.util.ArrayList;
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
  String gender;

  @EnumValue(Role.class)
  String role;

  @EnumValue(MusicGenre.class)
  String musicGenre;

  @EnumValue(TravelPattern.class)
  String travelPattern;

  @Min(0)
  @Max(7)
  Integer talkativeLevel;

  @Pattern(regexp = City.GEO_COORD_REGEXP)
  String latitude;

  @Pattern(regexp = City.GEO_COORD_REGEXP)
  String longitude;

  @Setter(AccessLevel.PROTECTED)
  List<String> cities = new ArrayList<>();
}
