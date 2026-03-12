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
  String id;

  @NonNull
  @NotNull
  String aboutMe;
}