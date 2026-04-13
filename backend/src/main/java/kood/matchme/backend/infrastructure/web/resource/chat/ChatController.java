package kood.matchme.backend.infrastructure.web.resource.chat;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;

import kood.matchme.backend.application.port.in.chat.QueryChatUseCase;
import kood.matchme.backend.application.port.in.chat.QueryMessageUseCase;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.infrastructure.mapper.domain.ChatMapper;
import kood.matchme.backend.infrastructure.web.resource.Auth;

@RestController
@RequestMapping("/api/users/{userId}/chats")
@PreAuthorize("#userId == authentication.principal")
@RequiredArgsConstructor
public class ChatController {

  private final QueryChatUseCase queryChatService;
  private final QueryMessageUseCase queryMessageUseCase;
  private final ChatMapper chatMapper;

  @GetMapping
  public ResponseEntity<List<ChatPreviewResponse>> get(
      @PathVariable String userId) {
    var callerId = Auth.getId();
    var chats = queryChatService.all(callerId);
    var dtos = chats.stream()
        .map(chatMapper::toPreview)
        .toList();
    return ResponseEntity.ok(dtos);
  }

  @GetMapping("/{chatId}")
  public ResponseEntity<ChatResponse> getById(
      @PathVariable String userId,
      @PathVariable String chatId,
      @RequestParam(defaultValue = "0") @Positive Integer page,
      @RequestParam(defaultValue = "20") @Positive Integer size) {
    var callerId = Auth.getId();
    var chat = queryChatService.byId(callerId, Id.of(chatId));
    var messages = queryMessageUseCase.byChatId(callerId, Id.of(chatId), page, size);
    var dto = chatMapper.toDto(chat, messages);
    return ResponseEntity.ok(dto);
  }

}
