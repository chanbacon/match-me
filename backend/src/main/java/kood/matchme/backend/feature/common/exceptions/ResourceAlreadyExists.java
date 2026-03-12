package kood.matchme.backend.feature.common.exceptions;

import lombok.*;

@AllArgsConstructor
@Getter
public class ResourceAlreadyExists extends RuntimeException {
  private String message;
}
