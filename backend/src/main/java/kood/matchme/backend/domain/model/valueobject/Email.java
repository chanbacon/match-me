package kood.matchme.backend.domain.model.valueobject;

import jakarta.validation.constraints.Pattern;

/**
 * Valid email
 */
public record Email(
    @Pattern(regexp = "\\w+@w+\\.\\w+") String address) {
}
