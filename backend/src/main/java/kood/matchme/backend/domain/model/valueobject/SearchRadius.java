package kood.matchme.backend.domain.model.valueobject;

import jakarta.validation.constraints.Positive;

/**
 * A radius in kilometers in which to perform search (e.g. users or cities)
 */
public record SearchRadius(
    @Positive double radius) {
}
