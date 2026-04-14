package kood.matchme.backend.infrastructure.web.resource.chat;

import jakarta.validation.constraints.NotBlank;

public record ChatRequest(
    @NotBlank String otherUserId) {
}
