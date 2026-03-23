package kood.matchme.backend.feature.preference.dto.v1;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.*;
import lombok.*;

import kood.matchme.backend.feature.bio.model.*;
import kood.matchme.backend.feature.common.annotations.EnumValue;

/**
 * DTO for POST/PUT requests
 */
@Data
public class PreferenceCreate {
  @NonNull
  @NotNull
  @Positive
  private Integer radius;

  @NonNull
  @NotNull
  @Min(Bio.MIN_TALKATIVE_LEVEL)
  @Max(Bio.MAX_TALKATIVE_LEVEL)
  private Integer talkativeLevel;

  @NonNull
  @NotNull
  @EnumValue(Role.class)
  private String role;

  @NonNull
  @NotNull
  private List<@EnumValue(Gender.class) String> genders = new ArrayList<>();

  @NonNull
  @NotNull
  private List<@EnumValue(MusicGenre.class) String> musicGenres = new ArrayList<>();

  @NonNull
  @NotNull
  private List<@EnumValue(TravelPattern.class) String> travelPatterns = new ArrayList<>();
}
