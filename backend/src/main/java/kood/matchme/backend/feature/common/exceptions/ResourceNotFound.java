package kood.matchme.backend.feature.common.exceptions;

import lombok.*;

@AllArgsConstructor
@Getter
public class ResourceNotFound extends RuntimeException {
  private String message;
}
