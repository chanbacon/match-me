package kood.matchme.backend.domain.model;

import kood.matchme.backend.domain.model.valueobject.Email;

public record SeederResult(
    String name,
    Email email,
    String password) {
}
