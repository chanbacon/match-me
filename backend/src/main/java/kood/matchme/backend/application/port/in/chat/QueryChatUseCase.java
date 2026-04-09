package kood.matchme.backend.application.port.in.chat;

import java.util.List;

import kood.matchme.backend.domain.model.Chat;
import kood.matchme.backend.domain.model.valueobject.Id;

public interface QueryChatUseCase {
  List<Id<Chat>> all();
  Chat byId(Id<Chat> chatId);
}
