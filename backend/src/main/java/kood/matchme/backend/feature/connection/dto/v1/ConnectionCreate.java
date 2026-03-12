package kood.matchme.backend.feature.connection.dto.v1;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
public class ConnectionCreate {
  @NotBlank
  String initiatorId;

  @NotBlank
  String receiverId;

  @NotBlank
  String status;
}
