package kood.matchme.backend.infrastructure.config.validation;

import java.util.Arrays;
import java.util.stream.Collectors;

import kood.matchme.backend.infrastructure.web.exception.InvalidPropertyValue;
import tools.jackson.core.JsonParser;
import tools.jackson.databind.DeserializationContext;
import tools.jackson.databind.ValueDeserializer;

public class StrictEnumDeserializer<T extends Enum<T>> extends ValueDeserializer<T> {

  private final Class<T> enumClass;
  private final String errorMessage;

  public StrictEnumDeserializer(Class<T> enumClass) {
    this.enumClass = enumClass;
    this.errorMessage = buildErrorMessage();
  }

  @Override
  public T deserialize(JsonParser p, DeserializationContext ctxt) {
    try {
      return Enum.valueOf(enumClass, p.getString());
    } catch (IllegalArgumentException ex) {
      throw new InvalidPropertyValue(errorMessage);
    }
  }

  private String buildErrorMessage() {
    String accepted = Arrays.stream(enumClass.getEnumConstants())
        .map(Enum::name)
        .collect(Collectors.joining(", "));

    return String.format(
        "Accepted values for '%s' are: %s",
        enumClass.getSimpleName(), accepted);
  }
}