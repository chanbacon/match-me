package kood.matchme.backend.infrastructure.websocket;

import java.security.Principal;
import java.time.Instant;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import kood.matchme.backend.application.port.in.chat.QueryChatUseCase;
import kood.matchme.backend.application.port.in.chat.SendMessageUseCase;
import kood.matchme.backend.domain.model.Chat;
import kood.matchme.backend.domain.model.Message;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.valueobject.MessageContent;
import kood.matchme.backend.infrastructure.websocket.payload.MessageRequest;
import kood.matchme.backend.infrastructure.websocket.payload.MessageResponse;
import kood.matchme.backend.infrastructure.websocket.payload.TypingRequest;
import kood.matchme.backend.infrastructure.websocket.payload.TypingResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequiredArgsConstructor
public class ChatWebSocket {

  private final SendMessageUseCase sendMessageUseCase;
  private final QueryChatUseCase queryChatUseCase;

  private final SimpMessagingTemplate messagingTemplate;

  private static final String QUEUE_ENDPOINT_MESSAGE = "/queue/messages";
  private static final String QUEUE_ENDPOINT_TYPING = "/queue/typing";

  @MessageMapping("/chat/send")
  public void sendMessage(
      @Payload MessageRequest messageRequest,
      Principal principal) {

    Id<User> callerId = Id.of(principal.getName());
    Id<Chat> chatId = Id.of(messageRequest.chatId());

    var content = MessageContent.from(messageRequest.content());
    var savedMessage = sendMessageUseCase.send(callerId, chatId, content);
    var chat = queryChatUseCase.byId(callerId, chatId);

    var response = toResponse(savedMessage, messageRequest.clientMessageId());

    chat.participantIds().forEach(userId -> messagingTemplate.convertAndSendToUser(
        userId.toString(),
        QUEUE_ENDPOINT_MESSAGE,
        response));
  }

  @MessageMapping("/chat/typing")
  public void sendMessage(
      @Payload TypingRequest typingRequest,
      Principal principal) {

    Id<User> callerId = Id.of(principal.getName());
    Id<Chat> chatId = Id.of(typingRequest.chatId());

    var chat = queryChatUseCase.byId(callerId, chatId);

    var response = new TypingResponse(
        typingRequest.chatId(),
        callerId.id().toString(),
        typingRequest.isTyping());

    chat.participantIds().stream()
        .filter(id -> !id.equals(callerId))
        .forEach(userId -> messagingTemplate.convertAndSendToUser(
            userId.toString(),
            QUEUE_ENDPOINT_TYPING,
            response));
  }

  private MessageResponse toResponse(Message message, String clientMessageId) {
    return new MessageResponse(
        message.id().toString(),
        message.chatId().toString(),
        message.senderId().toString(),
        message.content().content(),
        message.createdAt().toString(),
        message.readAt().map(Instant::toString).orElse(null),
        clientMessageId);
  }
}
