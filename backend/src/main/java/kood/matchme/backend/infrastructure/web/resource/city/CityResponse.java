package kood.matchme.backend.infrastructure.web.resource.city;

import java.math.BigDecimal;

public record CityResponse(
    String id,
    String name,
    BigDecimal latitude,
    BigDecimal longitude) {
}
