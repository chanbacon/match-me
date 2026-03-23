package kood.matchme.backend.feature.auth.dto.v1;

import lombok.*;

@Data
public class AuthResponse {
  @NonNull
  private String accessToken;
}
