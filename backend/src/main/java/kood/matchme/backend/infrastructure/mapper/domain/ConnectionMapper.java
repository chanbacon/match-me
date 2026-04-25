package kood.matchme.backend.infrastructure.mapper.domain;

import java.time.Instant;
import java.util.Optional;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import kood.matchme.backend.domain.model.Connection;
import kood.matchme.backend.domain.model.enums.ConnectionStatus;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.infrastructure.adapter.persistence.entity.ConnectionEntity;
import kood.matchme.backend.infrastructure.mapper.MappingConfig;
import kood.matchme.backend.infrastructure.web.resource.connection.ConnectionNewRequest;
import kood.matchme.backend.infrastructure.web.resource.connection.ConnectionPreviewResponse;
import kood.matchme.backend.infrastructure.web.resource.connection.ConnectionResponse;
import kood.matchme.backend.infrastructure.web.resource.connection.ConnectionUpdateRequest;

@Mapper(config = MappingConfig.class)
public interface ConnectionMapper {

  default Connection toDomain(ConnectionEntity entity) {
    return new Connection(
        new Id<>(entity.getId()),
        new Id<>(entity.getInitiator().getId()),
        new Id<>(entity.getReceiver().getId()),
        entity.getStatus(),
        entity.getInitiatedAt(),
        Optional.ofNullable(entity.getAcceptedAt()),
        Optional.ofNullable(entity.getRejectedAt()));
  }

  @Mapping(target = "initiator", source = "initiatorId")
  @Mapping(target = "receiver", source = "receiverId")
  ConnectionEntity toEntity(Connection connection);

  ConnectionResponse toDto(Connection connection);

  ConnectionPreviewResponse toPreview(Connection connection);

  Connection.Partial toPartial(ConnectionUpdateRequest request);

  Connection.New toNew(ConnectionNewRequest request);

  @Mapping(target = "status", source = "newStatus")
  default Connection withStatus(
      @MappingTarget Connection connection,
      ConnectionStatus newStatus) {
    return new Connection(
        connection.id(),
        connection.initiatorId(),
        connection.receiverId(),
        newStatus,
        connection.initiatedAt(),
        connection.acceptedAt(),
        connection.rejectedAt());
  }

  default String instantToString(Optional<Instant> instant) {
    return instant.map(Instant::toString).orElse(null);
  }

}
