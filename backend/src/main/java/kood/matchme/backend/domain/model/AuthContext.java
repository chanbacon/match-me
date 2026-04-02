package kood.matchme.backend.domain.model;

import kood.matchme.backend.domain.model.valueobject.Id;

public record AuthContext(
    Id<User> id) {
}
