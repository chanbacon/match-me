package kood.matchme.backend.feature.auth.dto.v1;

import jakarta.validation.constraints.*;
import lombok.*;

@Getter
public class AuthRequest {
  @NotNull
  @Pattern(regexp = "^\\w+@\\w+.\\w+$")
  String email;

  @NotNull
  @Size(min = 6)
  String password;
}
