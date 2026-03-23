package kood.matchme.backend.feature.profile.dto.v1;

import jakarta.validation.constraints.*;
import lombok.*;

/**
 * DTO for GET requests
 */
@Data
public class ProfileGet {
  @NonNull
  @NotNull
  private String id;

  @NonNull
  @NotNull
  private String aboutMe;
}