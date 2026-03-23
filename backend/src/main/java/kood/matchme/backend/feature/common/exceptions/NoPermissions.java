package kood.matchme.backend.feature.common.exceptions;

import lombok.*;

@AllArgsConstructor
@Getter
public class NoPermissions extends RuntimeException {
  private String message;
}
