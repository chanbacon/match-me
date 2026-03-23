package kood.matchme.backend.feature.connection.dto.v1;

import jakarta.validation.constraints.NotNull;
import lombok.*;

import kood.matchme.backend.feature.common.annotations.EnumValue;
import kood.matchme.backend.feature.connection.model.ConnectionStatus;

/**
 * DTO for GET requests
 */
@Data
public class ConnectionGet {
  @NonNull
  @NotNull
  private String id;

  @NonNull
  @NotNull
  private String initiatorId;

  @NonNull
  @NotNull
  private String receiverId;

  @NonNull
  @NotNull
  @EnumValue(ConnectionStatus.class)
  private String status;

  @NonNull
  @NotNull
  private String initiatedAt;

  private String acceptedAt;
  private String removedAt;
}
