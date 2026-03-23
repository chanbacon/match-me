package kood.matchme.backend.feature.connection.dto.v1;

import jakarta.validation.constraints.*;
import lombok.*;

import kood.matchme.backend.feature.common.annotations.EnumValue;
import kood.matchme.backend.feature.connection.model.ConnectionStatus;

/**
 * DTO for PATCH requests
 */
@Data
public class ConnectionUpdate {
  @Getter(AccessLevel.NONE)
  @NonNull
  @NotBlank
  @EnumValue(ConnectionStatus.class)
  private String status;

  public ConnectionStatus getStatus() {
    return ConnectionStatus.valueOf(status);
  }
}
