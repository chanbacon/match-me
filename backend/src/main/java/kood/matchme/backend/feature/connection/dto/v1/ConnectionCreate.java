package kood.matchme.backend.feature.connection.dto.v1;

import jakarta.validation.constraints.*;
import lombok.*;

/**
 * DTO for POST/PUT requests
 */
@Data
public class ConnectionCreate {
  @NonNull
  @NotBlank
  private String initiatorId;

  @NonNull
  @NotBlank
  private String receiverId;
}
