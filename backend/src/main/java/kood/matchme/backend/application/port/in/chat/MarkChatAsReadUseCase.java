package kood.matchme.backend.application.port.in.chat;

import kood.matchme.backend.domain.model.Chat;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;

public interface MarkChatAsReadUseCase {
  /**
   * Marks chat as read.
   */
  Chat markAsRead(Id<User> callerId, Id<Chat> chatId);
}
