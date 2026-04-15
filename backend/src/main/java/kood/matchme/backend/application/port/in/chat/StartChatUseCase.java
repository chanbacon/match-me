package kood.matchme.backend.application.port.in.chat;

import java.util.List;

import kood.matchme.backend.domain.model.Chat;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;

public interface StartChatUseCase {
  Chat start(Id<User> callerId, List<Id<User>> users);
}
