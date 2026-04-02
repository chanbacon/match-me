package kood.matchme.backend.infrastructure.web.resource.profile;

import jakarta.validation.constraints.NotNull;
import kood.matchme.backend.infrastructure.web.resource.Full;

public record ProfileRequest(
    @NotNull(groups = Full.class) String aboutMe) {
}