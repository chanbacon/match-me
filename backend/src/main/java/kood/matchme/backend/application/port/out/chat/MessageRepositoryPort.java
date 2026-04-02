package kood.matchme.backend.application.port.out.chat;

import java.util.List;

import kood.matchme.backend.domain.model.Chat;
import kood.matchme.backend.domain.model.Message;
import kood.matchme.backend.domain.model.valueobject.Id;

public interface MessageRepositoryPort {
  List<Message> findByChatId(Id<Chat> chatId);
  void save(Message message);
  void findById(Id<Message> messageId);
}
