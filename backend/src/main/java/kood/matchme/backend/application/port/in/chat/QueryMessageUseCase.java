package kood.matchme.backend.application.port.in.chat;

import java.util.List;
import java.util.Optional;

import kood.matchme.backend.domain.model.Chat;
import kood.matchme.backend.domain.model.Message;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;

public interface QueryMessageUseCase {
  List<Message> byChatId(Id<User> callerId, Id<Chat> chatId, int page, int size);
  Optional<Message> byId(Id<User> callerId, Id<Message> messageId);
}
