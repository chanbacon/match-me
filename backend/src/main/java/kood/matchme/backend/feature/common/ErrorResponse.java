package kood.matchme.backend.feature.common;

import lombok.*;

@Data
public class ErrorResponse {
  @NonNull
  private String error;

  @Override
  public String toString() {
    return asString(error);
  }

  public static String asString(String message) {
    return "{ \"error\": \""+ message +"\" }";
  }
}
