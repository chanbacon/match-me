package kood.matchme.backend.infrastructure.web.auth;

import jakarta.validation.constraints.*;

public record AuthRequest(
    @NotNull @Pattern(regexp = "^[a-zA-Z0-9_.-]+@[a-zA-Z]+\\.[a-zA-Z]+$") String email,
    @NotNull @Size(min = 6) String password) {
}
