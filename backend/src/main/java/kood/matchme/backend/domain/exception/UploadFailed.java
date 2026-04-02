package kood.matchme.backend.domain.exception;

import lombok.Getter;

@Getter
public class UploadFailed extends RuntimeException {

  private final String reason;

  public UploadFailed(String reason) {
    super(reason);
    this.reason = reason;
  }

}
