package kood.matchme.backend.infrastructure.web.resource.chat;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.RequiredArgsConstructor;
import kood.matchme.backend.application.port.in.chat.MarkChatAsReadUseCase;
import kood.matchme.backend.application.port.in.chat.QueryChatUseCase;
import kood.matchme.backend.application.port.in.chat.QueryMessageUseCase;
import kood.matchme.backend.application.port.in.chat.StartChatUseCase;
import kood.matchme.backend.domain.model.User;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.infrastructure.mapper.domain.ChatMapper;
import kood.matchme.backend.infrastructure.web.resource.Auth;

@RestController
@RequestMapping("/api/users/{userId}/chats")
@PreAuthorize("#userId == authentication.principal")
@RequiredArgsConstructor
public class ChatController {

  private final QueryChatUseCase queryChatService;
  private final MarkChatAsReadUseCase markChatAsReadUseCase;
  private final StartChatUseCase startChatUseCase;

  private final QueryMessageUseCase queryMessageUseCase;

  private final ChatMapper chatMapper;

  @PostMapping
  public ResponseEntity<ChatPreviewResponse> post(
      @PathVariable String userId,
      @Valid @RequestBody ChatRequest requestBody) {
    var callerId = Auth.getId();
    var otherId = Id.<User>of(requestBody.otherUserId());

    var chat = startChatUseCase.start(callerId, List.of(otherId));

    var dto = new ChatPreviewResponse(
        chat.id().toString(),
        otherId.toString(),
        null,
        null,
        false);

    return ResponseEntity.ok(dto);
  }

  @PostMapping("/{chatId}/read")
  public ResponseEntity<String> read(
      @PathVariable String userId,
      @PathVariable String chatId) {
    var callerId = Auth.getId();
    markChatAsReadUseCase.markAsRead(callerId, Id.of(chatId));
    return ResponseEntity.ok().build();
  }

  @GetMapping
  public ResponseEntity<List<ChatPreviewResponse>> getByUser(
      @PathVariable String userId,
      @RequestParam(required = false) String otherUserId) {
    var callerId = Auth.getId();

    var allChats = queryChatService.all(callerId);

    var chats = otherUserId == null
        ? allChats
        : allChats.stream()
            .filter(c -> c.participantIds().contains(Id.<User>of(otherUserId)))
            .toList();

    var dtos = chats.stream()
        .map(chat -> {
          var chatMessages = queryMessageUseCase.byChatId(callerId, chat.id(), 0, 1);
          var lastMessage = chatMessages.stream().findFirst();

          var lastMessageContent = lastMessage
              .map(m -> m.content().toString())
              .orElse(null);
          var lastMessageAt = lastMessage
              .map(m -> m.createdAt().toString())
              .orElse(null);

          var otherUser = chat.participantIds().stream()
              .filter(id -> !id.equals(callerId))
              .findFirst().get();

          return new ChatPreviewResponse(
              chat.id().toString(),
              otherUser.id().toString(),
              lastMessageContent,
              lastMessageAt,
              chat.hasUnread().contains(callerId));
        })
        .toList();

    return ResponseEntity.ok(dtos);
  }

  @GetMapping("/{chatId}")
  public ResponseEntity<ChatResponse> getById(
      @PathVariable String userId,
      @PathVariable String chatId,
      @RequestParam(defaultValue = "0") @PositiveOrZero Integer page,
      @RequestParam(defaultValue = "20") @Positive Integer size) {
    var callerId = Auth.getId();
    var chat = queryChatService.byId(callerId, Id.of(chatId));
    var messages = queryMessageUseCase.byChatId(callerId, Id.of(chatId), page, size);
    var dto = chatMapper.toDto(chat, messages, callerId);
    return ResponseEntity.ok(dto);
  }

}
