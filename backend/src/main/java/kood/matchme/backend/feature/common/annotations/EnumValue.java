package kood.matchme.backend.feature.common.annotations;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

/**
 * Annotation that marks that target field or parameter holds an enum value.
 * 
 * Supports validation with `@Valid`
 */
@Target({ ElementType.FIELD, ElementType.PARAMETER, ElementType.TYPE_USE })
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = EnumValidator.class)
public @interface EnumValue {
  Class<? extends Enum<?>> value();

  String message() default "must be a valid enum value";

  Class<?>[] groups() default {};

  Class<? extends Payload>[] payload() default {};
}
