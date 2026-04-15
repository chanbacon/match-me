package kood.matchme.backend.application.port.in.chat;

import java.util.List;
import java.util.Optional;

import kood.matchme.backend.domain.model.Chat;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;

public interface QueryChatUseCase {
  List<Chat> all(Id<User> callerId);
  Chat byId(Id<User> callerId, Id<Chat> chatId);
  Optional<Chat> byParticipatIds(List<Id<User>> participantIds);
}
