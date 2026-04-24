package kood.matchme.backend.application.port.out.chat;

import java.util.List;
import java.util.Optional;

import kood.matchme.backend.domain.model.Chat;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;

public interface ChatRepositoryPort {
  Optional<Chat> findById(Id<Chat> chatId);

  void save(Chat chat);

  List<Chat> findByUserId(Id<User> userId);

  Optional<Chat> findByParticipantIds(List<Id<User>> users);

  void markHasUnread(Id<Chat> chatId, List<Id<User>> list);
}
