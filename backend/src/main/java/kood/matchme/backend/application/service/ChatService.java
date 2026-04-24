package kood.matchme.backend.application.service;

import java.time.Instant;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;

import lombok.RequiredArgsConstructor;
import kood.matchme.backend.application.port.in.chat.MarkChatAsReadUseCase;
import kood.matchme.backend.application.port.in.chat.QueryChatUseCase;
import kood.matchme.backend.application.port.in.chat.StartChatUseCase;
import kood.matchme.backend.application.port.out.ConnectionRepositoryPort;
import kood.matchme.backend.application.port.out.chat.ChatRepositoryPort;
import kood.matchme.backend.domain.exception.AccessDenied;
import kood.matchme.backend.domain.exception.AlreadyExists;
import kood.matchme.backend.domain.exception.NotFound;
import kood.matchme.backend.domain.model.Chat;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.enums.ConnectionStatus;
import kood.matchme.backend.domain.model.valueobject.Id;

@DomainService
@RequiredArgsConstructor
public class ChatService implements QueryChatUseCase, StartChatUseCase, MarkChatAsReadUseCase {

  private final ChatRepositoryPort chatRepository;
  private final ConnectionRepositoryPort connectionRepository;

  @Override
  public List<Chat> all(Id<User> callerId) {
    return chatRepository.findByUserId(callerId).stream()
        .toList();
  }

  @Override
  public Chat byId(Id<User> callerId, Id<Chat> chatId) {
    return chatRepository.findById(chatId)
        .filter(c -> c.participantIds().contains(callerId))
        .orElseThrow(() -> new NotFound("Chat"));
  }

  @Override
  public Chat start(Id<User> callerId, List<Id<User>> userIds) {
    var participantIds = new HashSet<Id<User>>();
    participantIds.addAll(userIds);

    var noConnectionWithAnyParticipant = participantIds.stream()
        .anyMatch(id -> connectionRepository.findByParticipantIds(id, callerId)
            .filter(c -> c.status().equals(ConnectionStatus.Accepted))
            .isEmpty());

    if (noConnectionWithAnyParticipant)
      throw new NotFound("User");

    participantIds.add(callerId);

    var existingChat = chatRepository.findByParticipantIds(participantIds.stream().toList());
    if (existingChat.isPresent())
      throw new AlreadyExists("Chat");

    var chat = new Chat(
        Id.random(),
        participantIds.stream().toList(),
        List.of(),
        Instant.now(),
        participantIds.stream().filter(u -> !u.equals(callerId)).toList());

    chatRepository.save(chat);

    return chat;
  }

  @Override
  public Optional<Chat> byParticipatIds(List<Id<User>> participantIds) {
    var chat = chatRepository.findByParticipantIds(participantIds);
    return chat;
  }

  @Override
  public Chat markAsRead(Id<User> callerId, Id<Chat> chatId) {
    var chat = chatRepository.findById(chatId)
        .orElseThrow(() -> new NotFound("Chat"));

    var userIsParticipant = chat.participantIds().stream()
        .anyMatch(callerId::equals);

    if (!userIsParticipant)
      throw new AccessDenied();

    var updatedChat = new Chat(
        chat.id(),
        chat.participantIds(),
        chat.messageIds(),
        chat.createdAt(),
        chat.hasUnread().stream().filter(u -> !u.equals(callerId)).toList());

    chatRepository.save(updatedChat);
    return updatedChat;
  }

}
