package kood.matchme.backend.domain.model.valueobject;

import jakarta.validation.constraints.Pattern;

/**
 * Valid email
 */
public record Email(
    @Pattern(regexp = "^[a-z0-9_.-]+@[a-z]+\\.[a-z]+$") String address) {
}
