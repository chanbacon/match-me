package kood.matchme.backend.feature.user.dto;

import jakarta.validation.constraints.NotNull;
import lombok.*;

@Data
public class UserGet {
  @NonNull
  @NotNull
  String id;

  String name;
  String profilePictureUrl;
}
