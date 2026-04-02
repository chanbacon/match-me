package kood.matchme.backend.infrastructure.web.resource.connection;

import jakarta.validation.constraints.*;

public record ConnectionNewRequest(
    @NotNull String receiverId) {
}
