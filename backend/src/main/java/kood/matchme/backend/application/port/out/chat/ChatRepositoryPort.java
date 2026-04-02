package kood.matchme.backend.application.port.out.chat;

import java.util.Optional;

import kood.matchme.backend.domain.model.Chat;
import kood.matchme.backend.domain.model.valueobject.Id;

public interface ChatRepositoryPort {
  Optional<Chat> byId(Id<Chat> chatId);
  void save(Chat chat);
}
