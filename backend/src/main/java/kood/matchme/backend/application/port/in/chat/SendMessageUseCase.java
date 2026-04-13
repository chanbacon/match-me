package kood.matchme.backend.application.port.in.chat;

import kood.matchme.backend.domain.model.Chat;
import kood.matchme.backend.domain.model.Message;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.valueobject.MessageContent;

public interface SendMessageUseCase {
  Message send(Id<User> callerId, Id<Chat> chatId, MessageContent content);
}
