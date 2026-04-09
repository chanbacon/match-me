package kood.matchme.backend.application.port.in.chat;

import kood.matchme.backend.domain.model.Chat;
import kood.matchme.backend.domain.model.Message;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.valueobject.MessageContent;

public interface SendMessageUseCase {
  Message send(Id<Chat> chatId, MessageContent content);
}
