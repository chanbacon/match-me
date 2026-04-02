package kood.matchme.backend.infrastructure.web.resource.city;

import jakarta.validation.constraints.*;

import kood.matchme.backend.domain.model.valueobject.Location;
import kood.matchme.backend.infrastructure.web.resource.Full;

public record CityRequest(
    @NotNull(groups = Full.class) String name,
    @NotNull(groups = Full.class) @Min(Location.LATITUDE_MIN) @Max(Location.LATITUDE_MAX) Double latitude,
    @NotNull(groups = Full.class) @Min(Location.LONGITUDE_MIN) @Max(Location.LONGITUDE_MAX) Double longitude) {
}
