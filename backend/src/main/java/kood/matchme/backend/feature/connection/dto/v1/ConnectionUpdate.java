package kood.matchme.backend.feature.connection.dto.v1;

import jakarta.validation.constraints.*;
import lombok.*;

@Data
public class ConnectionUpdate {
  @NotBlank
  String status;
}
