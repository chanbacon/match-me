package kood.matchme.backend.infrastructure.websocket;

import java.security.Principal;
import java.time.Instant;
import java.util.List;

import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import kood.matchme.backend.application.port.in.chat.QueryChatUseCase;
import kood.matchme.backend.application.port.in.chat.SendMessageUseCase;
import kood.matchme.backend.application.port.in.chat.StartChatUseCase;
import kood.matchme.backend.domain.model.Chat;
import kood.matchme.backend.domain.model.Message;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.valueobject.MessageContent;
import kood.matchme.backend.infrastructure.websocket.payload.ChatRequest;
import kood.matchme.backend.infrastructure.websocket.payload.MessageRequest;
import kood.matchme.backend.infrastructure.websocket.payload.MessageResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Controller
@RequiredArgsConstructor
public class ChatWebSocket {

  private final StartChatUseCase startChatUseCase;
  private final SendMessageUseCase sendMessageUseCase;
  private final QueryChatUseCase queryChatUseCase;

  private final SimpMessagingTemplate messagingTemplate;

  private static final String QUEUE_ENDPOINT_MESSAGE = "/queue/messages";
  private static final String QUEUE_ENDPOINT_CHAT = "/queue/new-chats";

  /**
   * Creates a new chat between the authenticated user and the given participant.
   * Notifies all participants via {@code /user/queue/new-chats}.
   */
  @MessageMapping("/chat.create")
  public void newChat(
      @Payload ChatRequest chatRequest,
      Principal principal) {

    var callerId = Id.<User>of(principal.toString());
    var participantIds = List.of(Id.<User>of(chatRequest.userId()));
    var chat = startChatUseCase.start(callerId, participantIds);

    // Notify every participant, including the creator
    chat.participantIds().forEach(userId -> messagingTemplate.convertAndSendToUser(
        userId.toString(),
        QUEUE_ENDPOINT_CHAT,
        chat));
  }

  @MessageMapping("/chat/send")
  public void sendMessage(
      @Payload MessageRequest messageRequest,
      Principal principal) {

    Id<User> callerId = Id.of(principal.toString());
    Id<Chat> chatId = Id.of(messageRequest.chatId());

    var content = MessageContent.from(messageRequest.content());
    var savedMessage = sendMessageUseCase.send(callerId, chatId, content);
    var chat = queryChatUseCase.byId(callerId, chatId);

    var response = toResponse(savedMessage, messageRequest.clientMessageId());

    chat.participantIds().forEach(userId -> messagingTemplate.convertAndSendToUser(
        userId.toString(),
        QUEUE_ENDPOINT_MESSAGE,
        response));

    log.debug("Message {} delivered to {} participants in chat {}",
        savedMessage.id(), chat.participantIds().size(), chatId);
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
