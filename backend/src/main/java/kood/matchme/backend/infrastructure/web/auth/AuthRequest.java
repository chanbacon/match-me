package kood.matchme.backend.infrastructure.web.auth;

import jakarta.validation.constraints.*;

public record AuthRequest(
    @NotNull @Pattern(regexp = "^\\w+@\\w+.\\w+$") String email,
    @NotNull @Size(min = 6) String password) {
}
