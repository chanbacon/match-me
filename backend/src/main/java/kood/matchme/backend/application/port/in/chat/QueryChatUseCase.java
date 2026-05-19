package kood.matchme.backend.application.port.in.chat;

import java.util.List;
import java.util.Optional;

import kood.matchme.backend.domain.model.Chat;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;

public interface QueryChatUseCase {
  /**
   * Returns all chats that the caller is participant of.
   */
  List<Chat> all(Id<User> callerId);

  /**
   * Finds chat by its id.
   */
  Chat byId(Id<User> callerId, Id<Chat> chatId);

  /**
   * Finds chat by its participants.
   */
  Optional<Chat> byParticipatIds(List<Id<User>> participantIds);
}
