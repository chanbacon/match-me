package kood.matchme.backend.application.port.in.chat;

import java.util.List;
import java.util.Optional;

import kood.matchme.backend.domain.model.Chat;
import kood.matchme.backend.domain.model.valueobject.Id;

public interface QueryChatUseCase {
  List<Id<Chat>> all();
  Optional<Chat> byId(Id<Chat> chatId);
}
