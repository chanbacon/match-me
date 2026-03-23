package kood.matchme.backend.feature.user.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
public class UserGet {
  @NonNull
  @NotNull
  private String id;

  private String name;
  private String profilePictureUrl;
}
