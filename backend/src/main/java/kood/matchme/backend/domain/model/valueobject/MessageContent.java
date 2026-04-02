package kood.matchme.backend.domain.model.valueobject;

public record MessageContent(
    String content) {

  @Override
  public final String toString() {
    return content;
  }
}
