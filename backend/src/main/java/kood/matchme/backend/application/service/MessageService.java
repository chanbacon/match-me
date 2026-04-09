package kood.matchme.backend.application.service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import lombok.RequiredArgsConstructor;

import kood.matchme.backend.application.port.in.chat.QueryMessageUseCase;
import kood.matchme.backend.application.port.in.chat.SendMessageUseCase;
import kood.matchme.backend.application.port.out.ConnectionRepositoryPort;
import kood.matchme.backend.application.port.out.auth.AuthenticationPort;
import kood.matchme.backend.application.port.out.chat.ChatRepositoryPort;
import kood.matchme.backend.application.port.out.chat.MessageRepositoryPort;
import kood.matchme.backend.domain.exception.AccessDenied;
import kood.matchme.backend.domain.exception.NotFound;
import kood.matchme.backend.domain.model.Chat;
import kood.matchme.backend.domain.model.Message;
import kood.matchme.backend.domain.model.enums.ConnectionStatus;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.valueobject.MessageContent;

@DomainService
@RequiredArgsConstructor
public class MessageService implements SendMessageUseCase, QueryMessageUseCase {

  private final AuthenticationPort authPort;
  private final ChatRepositoryPort chatRepository;
  private final MessageRepositoryPort messageRepository;
  private final ConnectionRepositoryPort connectionRepository;

  @Override
  public Message send(Id<Chat> chatId, MessageContent content) {
    var userId = authPort.getContext().id();

    var chat = chatRepository.findById(chatId)
        .orElseThrow(() -> new NotFound("Chat"));

    var noConnectionWithAnyParticipant = chat.participantIds().stream()
        .anyMatch(id -> connectionRepository.findByParticipantIds(id, userId)
            .filter(c -> c.status().equals(ConnectionStatus.Accepted))
            .isEmpty());

    if (noConnectionWithAnyParticipant)
      throw new AccessDenied();

    var message = new Message(
        Id.random(),
        chat.id(),
        userId,
        content,
        Instant.now(),
        Optional.empty());

    messageRepository.save(message);

    return message;
  }

  @Override
  public Optional<Message> byId(Id<Message> messageId) {
    var userId = authPort.getContext().id();

    return messageRepository.findById(messageId)
        .flatMap(message -> {
          var chat = chatRepository.findById(message.chatId())
              .orElseThrow(() -> new IllegalStateException("Dangling Message without Chat: " + messageId));

          if (!chat.participantIds().contains(userId))
            return Optional.empty();

          return Optional.of(message);
        });
  }

  @Override
  public List<Message> byChatId(Id<Chat> chatId, int page, int size) {
    var userId = authPort.getContext().id();

    var chat = chatRepository.findById(chatId)
        .filter(c -> c.participantIds().contains(userId))
        .orElseThrow(() -> new NotFound("Chat"));

    var messages = messageRepository.findByChatId(chat.id(), page, size);
    return messages;
  }

}
