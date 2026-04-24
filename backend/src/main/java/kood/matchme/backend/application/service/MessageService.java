package kood.matchme.backend.application.service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import lombok.RequiredArgsConstructor;

import kood.matchme.backend.application.port.in.chat.QueryMessageUseCase;
import kood.matchme.backend.application.port.in.chat.SendMessageUseCase;
import kood.matchme.backend.application.port.out.chat.ChatRepositoryPort;
import kood.matchme.backend.application.port.out.chat.MessageRepositoryPort;
import kood.matchme.backend.domain.exception.NotFound;
import kood.matchme.backend.domain.model.Chat;
import kood.matchme.backend.domain.model.Message;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.valueobject.MessageContent;

@DomainService
@RequiredArgsConstructor
public class MessageService implements SendMessageUseCase, QueryMessageUseCase {

  private final ChatRepositoryPort chatRepository;
  private final MessageRepositoryPort messageRepository;

  @Override
  public Message send(Id<User> callerId, Id<Chat> chatId, MessageContent content) {
    var chat = chatRepository.findById(chatId)
        .orElseThrow(() -> new NotFound("Chat"));

    var message = new Message(
        Id.random(),
        chat.id(),
        callerId,
        content,
        Instant.now(),
        Optional.empty());

    messageRepository.save(message);
    chatRepository.markHasUnread(chatId, chat.participantIds().stream().filter(u -> !u.equals(callerId)).toList());

    return message;
  }

  @Override
  public Optional<Message> byId(Id<User> callerId, Id<Message> messageId) {
    return messageRepository.findById(messageId)
        .flatMap(message -> {
          var chat = chatRepository.findById(message.chatId())
              .orElseThrow(() -> new IllegalStateException("Dangling Message without Chat: " + messageId));

          if (!chat.participantIds().contains(callerId))
            return Optional.empty();

          return Optional.of(message);
        });
  }

  @Override
  public List<Message> byChatId(Id<User> callerId, Id<Chat> chatId, int page, int size) {
    var chat = chatRepository.findById(chatId)
        .filter(c -> c.participantIds().contains(callerId))
        .orElseThrow(() -> new NotFound("Chat"));

    var messages = messageRepository.findByChatId(chat.id(), page, size);
    return messages;
  }

}
