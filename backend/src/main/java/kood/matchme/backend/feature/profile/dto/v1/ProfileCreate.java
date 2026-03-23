package kood.matchme.backend.feature.profile.dto.v1;

import jakarta.validation.constraints.NotNull;
import lombok.*;

/**
 * DTO for POST/PUT requests
 */
@Data
public class ProfileCreate {
  @NonNull
  @NotNull
  private String aboutMe;
}