package kood.matchme.backend.infrastructure.mapper.valueobject;

import org.mapstruct.Mapper;

import kood.matchme.backend.domain.model.valueobject.MessageContent;

@Mapper(componentModel = "spring")
public interface MessageContentMapper {
  default String toString(MessageContent content) {
    return content.toString();
  }

  default MessageContent fromString(String text) {
    return MessageContent.from(text);
  }
}
