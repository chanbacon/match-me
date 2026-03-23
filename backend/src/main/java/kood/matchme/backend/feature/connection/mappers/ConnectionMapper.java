package kood.matchme.backend.feature.connection.mappers;

import org.mapstruct.*;

import kood.matchme.backend.feature.connection.dto.v1.ConnectionGet;
import kood.matchme.backend.feature.connection.model.Connection;

/**
 * Mapper between Profile DTOs and JPA entities
 */
@Mapper(componentModel = "spring")
public abstract class ConnectionMapper {

  // GET
  @Mapping(target = "initiatorId", source = "connection", qualifiedByName = "encodeInitiator")
  @Mapping(target = "receiverId", source = "connection", qualifiedByName = "encodeReceiver")
  public abstract ConnectionGet get(Connection connection);

  @Named("encodeInitiator")
  protected String encodeInitiator(Connection connection) {
    return connection.getInitiator().getId();
  }

  @Named("encodeReceiver")
  protected String encodeReceiver(Connection connection) {
    return connection.getReceiver().getId();
  }

}