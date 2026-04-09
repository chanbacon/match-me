package kood.matchme.backend.infrastructure.mapper.domain;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import kood.matchme.backend.domain.model.Message;
import kood.matchme.backend.infrastructure.adapter.persistence.entity.MessageEntity;
import kood.matchme.backend.infrastructure.mapper.MappingConfig;
import kood.matchme.backend.infrastructure.web.resource.chat.MessageResponse;

@Mapper(config = MappingConfig.class)
public interface MessageMapper {
  @Mapping(target = "chat", source = "chatId")
  @Mapping(target = "sender", source = "senderId")
  MessageEntity toEntity(Message message);

  @Mapping(target = "chatId", source = "chat")
  @Mapping(target = "senderId", source = "sender")
  Message toDomain(MessageEntity entity);

  MessageResponse toDto(Message message);
}
