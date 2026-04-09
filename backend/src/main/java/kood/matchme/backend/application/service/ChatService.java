package kood.matchme.backend.application.service;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;

import lombok.RequiredArgsConstructor;

import kood.matchme.backend.application.port.in.chat.QueryChatUseCase;
import kood.matchme.backend.application.port.in.chat.StartChatUseCase;
import kood.matchme.backend.application.port.out.ConnectionRepositoryPort;
import kood.matchme.backend.application.port.out.auth.AuthenticationPort;
import kood.matchme.backend.application.port.out.chat.ChatRepositoryPort;
import kood.matchme.backend.domain.exception.AlreadyExists;
import kood.matchme.backend.domain.exception.NotFound;
import kood.matchme.backend.domain.model.Chat;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.enums.ConnectionStatus;
import kood.matchme.backend.domain.model.valueobject.Id;

@DomainService
@RequiredArgsConstructor
public class ChatService implements QueryChatUseCase, StartChatUseCase {

  private final AuthenticationPort authPort;
  private final ChatRepositoryPort chatRepository;
  private final ConnectionRepositoryPort connectionRepository;

  @Override
  public List<Id<Chat>> all() {
    var userId = authPort.getContext().id();
    return chatRepository.findByUserId(userId).stream()
        .map(Chat::id)
        .toList();
  }

  @Override
  public Chat byId(Id<Chat> chatId) {
    var userId = authPort.getContext().id();
    return chatRepository.findById(chatId)
        .filter(c -> c.participantIds().contains(userId))
        .orElseThrow(() -> new NotFound("Chat"));
  }

  @Override
  public Chat start(List<Id<User>> userIds) {
    var userId = authPort.getContext().id();

    var participantIds = new HashSet<Id<User>>();
    participantIds.addAll(userIds);

    var noConnectionWithAnyParticipant = participantIds.stream()
        .anyMatch(id -> connectionRepository.findByParticipantIds(id, userId)
            .filter(c -> c.status().equals(ConnectionStatus.Accepted))
            .isEmpty());

    if (noConnectionWithAnyParticipant)
      throw new NotFound("User");

    participantIds.add(userId);

    var existingChat = chatRepository.findByParticipantIds(participantIds.stream().toList());
    if (existingChat.isPresent())
      throw new AlreadyExists("Chat");

    var chat = new Chat(
        Id.random(),
        participantIds.stream().toList(),
        List.of(),
        Instant.now());

    chatRepository.save(chat);

    return chat;
  }

}
