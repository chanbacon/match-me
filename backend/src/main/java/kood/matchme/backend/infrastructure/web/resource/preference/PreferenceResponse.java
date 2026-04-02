package kood.matchme.backend.infrastructure.web.resource.preference;

import java.util.List;

public record PreferenceResponse(
    String id,
    Double radius,
    Integer talkativeLevel,
    String role,
    List<String> genders) {
}
