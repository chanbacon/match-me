package kood.matchme.backend.infrastructure.web.resource.connection;

import kood.matchme.backend.domain.model.enums.ConnectionStatus;

public record ConnectionUpdateRequest(
    ConnectionStatus status) {
}
