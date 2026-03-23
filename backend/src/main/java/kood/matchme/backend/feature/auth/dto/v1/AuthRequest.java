package kood.matchme.backend.feature.auth.dto.v1;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
public class AuthRequest {
  @NonNull
  @NotNull
  @Pattern(regexp = "^\\w+@\\w+.\\w+$")
  private String email;

  @NonNull
  @NotNull
  @Size(min = 6)
  private String password;
}
