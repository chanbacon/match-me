package kood.matchme.backend.feature.common.exceptions;

import lombok.*;

@AllArgsConstructor
@Getter
public class InvalidPropertyValue extends RuntimeException {
  private String message;
}
