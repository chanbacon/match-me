package kood.matchme.backend.infrastructure.web.resource.connection;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import lombok.RequiredArgsConstructor;
import kood.matchme.backend.application.port.in.connection.FriendsQueryUseCase;
import kood.matchme.backend.application.port.in.connection.FriendsRequestUseCase;
import kood.matchme.backend.application.port.in.connection.FriendsUpdateUseCase;
import kood.matchme.backend.domain.exception.NotFound;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.infrastructure.mapper.domain.ConnectionMapper;
import kood.matchme.backend.infrastructure.web.resource.Auth;

@RestController
@RequestMapping("/api/users/{userId}/connections")
@PreAuthorize("#userId == authentication.principal")
@RequiredArgsConstructor
public class UserConnectionsController {

  private final FriendsRequestUseCase createConnectionService;
  private final FriendsUpdateUseCase updateConnectionService;
  private final FriendsQueryUseCase queryConnectionService;
  private final ConnectionMapper mapper;

  @GetMapping
  public ResponseEntity<List<ConnectionPreviewResponse>> get(
      @PathVariable String userId) {
    var callerId = Auth.getId();
    var connections = queryConnectionService.all(
        callerId)
        .parallelStream()
        .map(mapper::toPreview)
        .toList();
    return ResponseEntity.ok(connections);
  }

  @GetMapping("/{connectionId}")
  public ResponseEntity<ConnectionResponse> get(
      @PathVariable String userId,
      @PathVariable String connectionId) {
    var callerId = Auth.getId();
    var connection = queryConnectionService.byId(callerId, Id.of(connectionId))
        .map(mapper::toDto)
        .orElseThrow(() -> new NotFound("Connection"));
    return ResponseEntity.ok(connection);
  }

  @PostMapping
  public ResponseEntity<ConnectionResponse> post(
      @PathVariable String userId,
      @Valid @RequestBody ConnectionNewRequest request) {
    var callerId = Auth.getId();
    var newConnection = mapper.toNew(request);
    var created = createConnectionService.create(callerId, newConnection);
    var dto = mapper.toDto(created);
    var uri = URI.create("/api/users/" + userId + "/connections/" + dto.id());
    return ResponseEntity.created(uri).body(dto);
  }

  @PatchMapping("/{connectionId}")
  public ResponseEntity<ConnectionResponse> patch(
      @PathVariable String userId,
      @PathVariable String connectionId,
      @Valid @RequestBody ConnectionUpdateRequest connectionUpdate) {
    var callerId = Auth.getId();
    var partial = mapper.toPartial(connectionUpdate);
    updateConnectionService.update(callerId, Id.of(connectionId), partial);
    return ResponseEntity.ok().build();
  }

}