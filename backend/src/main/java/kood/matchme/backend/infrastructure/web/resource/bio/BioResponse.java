package kood.matchme.backend.infrastructure.web.resource.bio;

import java.math.BigDecimal;
import java.util.List;

public record BioResponse(
    String id,
    String gender,
    String role,
    List<String> musicGenres,
    List<String> travelPatterns,
    Integer talkativeLevel,
    BigDecimal latitude,
    BigDecimal longitude,
    List<String> frequentDestinations) {
}