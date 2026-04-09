package kood.matchme.backend.infrastructure.websocket;

import java.util.List;

import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

import kood.matchme.backend.application.port.in.chat.SendMessageUseCase;
import kood.matchme.backend.application.port.in.chat.StartChatUseCase;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.domain.model.valueobject.MessageContent;
import lombok.RequiredArgsConstructor;

@Controller
@RequiredArgsConstructor
public class ChatWebSocket {

  private final StartChatUseCase startChatUseCase;
  private final SendMessageUseCase sendMessageUseCase;
  private final SimpMessagingTemplate simpMessagingTemplate;

  @MessageMapping("/chat.create")
  public void newChat(
      @Payload ChatPayload chatPayload) {

    var participantIds = List.of(chatPayload.userId()).stream()
        .map(Id::<User>of)
        .toList();
    var chat = startChatUseCase.start(participantIds);

    participantIds.forEach(user -> {
      simpMessagingTemplate.convertAndSendToUser(
          user.toString(),
          "/queue/new-chats",
          chat);
    });
  }

  @MessageMapping("/chat/{chatId}")
  @SendTo("/topic/chat/{chatId}")
  public void newMessage(
      @DestinationVariable String chatId,
      @Payload MessagePayload message) {

    var content = MessageContent.from(message.content());
    sendMessageUseCase.send(Id.of(chatId), content);
  }

}
