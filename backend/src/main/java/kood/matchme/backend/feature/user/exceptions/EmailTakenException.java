package kood.matchme.backend.feature.user.exceptions;

import lombok.*;

@Getter
@AllArgsConstructor
public class EmailTakenException extends Exception {
  String email;
}
