package kood.matchme.backend.feature.common.annotations;

import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import kood.matchme.backend.feature.common.exceptions.InvalidPropertyValue;

/**
 * Validates that `EnumValue` annotation's target is indeed a value of that enum
 */
public class EnumValidator implements ConstraintValidator<EnumValue, String> {
  private String enumName;
  private Set<String> acceptedValues;

  @Override
  public void initialize(EnumValue annotation) {
    acceptedValues = Stream.of(annotation.value().getEnumConstants())
        .map(Enum::name)
        .collect(Collectors.toSet());
    enumName = annotation.value().getSimpleName();
  }

  @Override
  public boolean isValid(String value, ConstraintValidatorContext context) {
    if (value == null || acceptedValues.contains(value))
      return true;

    var message = String.format("Accepted values for '%s' are '%s'",
        enumName,
        String.join(", ", acceptedValues));

    throw new InvalidPropertyValue(message);
  }

}
