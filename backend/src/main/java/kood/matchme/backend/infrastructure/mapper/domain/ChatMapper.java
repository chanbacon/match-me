package kood.matchme.backend.infrastructure.mapper.domain;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import kood.matchme.backend.domain.model.Chat;
import kood.matchme.backend.domain.model.Message;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.infrastructure.adapter.persistence.entity.ChatEntity;
import kood.matchme.backend.infrastructure.mapper.MappingConfig;
import kood.matchme.backend.infrastructure.web.resource.chat.ChatPreviewResponse;
import kood.matchme.backend.infrastructure.web.resource.chat.ChatResponse;

@Mapper(config = MappingConfig.class)
public interface ChatMapper {
  @Mapping(target = "messages", source = "messageIds")
  @Mapping(target = "participants", source = "participantIds")
  ChatEntity toEntity(Chat chat);
  
  @Mapping(target = "messageIds", source = "messages")
  @Mapping(target = "participantIds", source = "participants")
  Chat toDomain(ChatEntity entity);

  ChatPreviewResponse toPreview(Id<Chat> chatId);

  ChatResponse toDto(Chat chat, List<Message> messages);
}
