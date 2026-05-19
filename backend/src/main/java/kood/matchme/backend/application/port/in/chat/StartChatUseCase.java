package kood.matchme.backend.application.port.in.chat;

import java.util.List;

import kood.matchme.backend.domain.model.Chat;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;

public interface StartChatUseCase {
  /**
   * Creates a chat with list of users.
   * 
   * @param callerId chat creator
   * @param users participants of the chat
   */
  Chat start(Id<User> callerId, List<Id<User>> users);
}
