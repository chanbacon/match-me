package kood.matchme.backend.infrastructure.web.resource.bio;

import java.util.List;

import jakarta.validation.constraints.*;

import kood.matchme.backend.domain.model.enums.*;
import kood.matchme.backend.domain.model.valueobject.*;
import kood.matchme.backend.infrastructure.web.resource.Full;

public record BioRequest(
    @NotNull(groups = Full.class) Gender gender,
    @NotNull(groups = Full.class) Role role,
    @NotNull(groups = Full.class) List<MusicGenre> musicGenres,
    @NotNull(groups = Full.class) List<TravelPattern> travelPatterns,
    @NotNull(groups = Full.class) @Min(TalkativeLevel.MIN_TALKATIVE_LEVEL) @Max(TalkativeLevel.MAX_TALKATIVE_LEVEL) Integer talkativeLevel,
    @NotNull(groups = Full.class) @Min(Location.LATITUDE_MIN) @Max(Location.LATITUDE_MAX) Double latitude,
    @NotNull(groups = Full.class) @Min(Location.LONGITUDE_MIN) @Max(Location.LONGITUDE_MAX) Double longitude,
    @NotNull(groups = Full.class) List<String> frequentDestinations) {
}
