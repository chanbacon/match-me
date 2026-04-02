package kood.matchme.backend.infrastructure.web.resource.preference;

import java.util.List;

import jakarta.validation.constraints.*;

import kood.matchme.backend.domain.model.enums.*;
import kood.matchme.backend.domain.model.valueobject.TalkativeLevel;
import kood.matchme.backend.infrastructure.web.resource.Full;

public record PreferenceRequest(
    @NotNull(groups = Full.class) @Positive Double radius,
    @NotNull(groups = Full.class) @Min(TalkativeLevel.MIN_TALKATIVE_LEVEL) @Max(TalkativeLevel.MAX_TALKATIVE_LEVEL) Integer talkativeLevel,
    @NotNull(groups = Full.class) Role role,
    @NotNull(groups = Full.class) List<Gender> genders) {
}
