package kood.matchme.backend.domain.model.valueobject;

import java.util.UUID;

/**
 * Marker interface for differentiating ids of domain entities
 */
public record Id<T>(UUID id) {

  public static <T> Id<T> random() {
    return new Id<T>(UUID.randomUUID());
  }

  public static <T> Id<T> of(String id) {
    return new Id<T>(UUID.fromString(id));
  }

  @Override
  public String toString() {
    return id.toString();
  }

}
