package kood.matchme.backend.feature.preference.dto.v1;

import java.util.List;

import jakarta.validation.constraints.*;
import lombok.*;

import kood.matchme.backend.feature.bio.model.*;
import kood.matchme.backend.feature.common.annotations.EnumValue;

/**
 * DTO for PATCH requests
 */
@Data
public class PreferenceUpdate {
  @Positive
  private Integer radius;

  @Min(Bio.MIN_TALKATIVE_LEVEL)
  @Max(Bio.MAX_TALKATIVE_LEVEL)
  private Integer talkativeLevel;

  @EnumValue(Role.class)
  private String role;

  private List<@EnumValue(Gender.class) String> genders;
  private List<@EnumValue(MusicGenre.class) String> musicGenres;
  private List<@EnumValue(TravelPattern.class) String> travelPatterns;
}
