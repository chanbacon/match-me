package kood.matchme.backend.infrastructure.mapper.domain;

import java.time.Instant;
import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import kood.matchme.backend.domain.model.Chat;
import kood.matchme.backend.domain.model.Message;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.infrastructure.adapter.persistence.entity.ChatEntity;
import kood.matchme.backend.infrastructure.mapper.MappingConfig;
import kood.matchme.backend.infrastructure.web.resource.chat.ChatResponse;
import kood.matchme.backend.infrastructure.web.resource.chat.MessageResponse;

@Mapper(config = MappingConfig.class)
public interface ChatMapper {
  @Mapping(target = "messages", source = "messageIds")
  @Mapping(target = "participants", source = "participantIds")
  ChatEntity toEntity(Chat chat);

  @Mapping(target = "messageIds", source = "messages")
  @Mapping(target = "participantIds", source = "participants")
  Chat toDomain(ChatEntity entity);

  default ChatResponse toDto(Chat chat, List<Message> messages, Id<User> userId) {
    return new ChatResponse(
        chat.id().toString(),
        chat.participantIds().stream().map(Id::toString).toList(),
        messages.stream().map(m -> new MessageResponse(
            m.id().toString(),
            m.content().toString(),
            m.senderId().toString(),
            m.chatId().toString(),
            m.createdAt().toString(),
            m.readAt().map(Instant::toString).orElse(null))).toList(),
        chat.createdAt().toString(),
        chat.hasUnread().contains(userId));
  }
}
