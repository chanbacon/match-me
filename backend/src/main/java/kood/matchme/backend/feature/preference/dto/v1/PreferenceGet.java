package kood.matchme.backend.feature.preference.dto.v1;

import java.util.ArrayList;
import java.util.List;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import kood.matchme.backend.feature.bio.model.Bio;
import kood.matchme.backend.feature.bio.model.Gender;
import kood.matchme.backend.feature.bio.model.MusicGenre;
import kood.matchme.backend.feature.bio.model.Role;
import kood.matchme.backend.feature.bio.model.TravelPattern;
import kood.matchme.backend.feature.common.annotations.EnumValue;
import lombok.*;

/**
 * DTO for GET requests
 */
@Data
public class PreferenceGet {
  @NonNull
  @NotNull
  private String id;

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
