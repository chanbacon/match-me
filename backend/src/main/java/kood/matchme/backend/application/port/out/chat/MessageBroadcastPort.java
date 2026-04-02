package kood.matchme.backend.application.port.out.chat;

import kood.matchme.backend.domain.model.Chat;
import kood.matchme.backend.domain.model.Message;
import kood.matchme.backend.domain.model.valueobject.Id;

public interface MessageBroadcastPort {
  void notifyChat(Id<Chat> chatId, Message messageId);
}
