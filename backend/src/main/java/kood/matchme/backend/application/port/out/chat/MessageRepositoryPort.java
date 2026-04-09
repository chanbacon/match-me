package kood.matchme.backend.application.port.out.chat;

import java.util.List;
import java.util.Optional;

import kood.matchme.backend.domain.model.Chat;
import kood.matchme.backend.domain.model.Message;
import kood.matchme.backend.domain.model.valueobject.Id;

public interface MessageRepositoryPort {
  List<Message> findByChatId(Id<Chat> chatId, int page, int size);

  void save(Message message);

  Optional<Message> findById(Id<Message> messageId);

  List<Optional<Message>> findAllByIds(List<Id<Message>> ids);
}
