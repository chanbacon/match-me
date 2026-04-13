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
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.infrastructure.mapper.domain.ConnectionMapper;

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
  public ResponseEntity<List<ConnectionResponse>> get(
      @PathVariable String userId) {
    var connections = queryConnectionService.all()
        .parallelStream()
        .map(mapper::toDto)
        .toList();
    return ResponseEntity.ok(connections);
  }

  @PostMapping
  public ResponseEntity<ConnectionResponse> post(
      @PathVariable String userId,
      @Valid @RequestBody ConnectionNewRequest request) {
    var newConnection = mapper.toNew(request);
    var created = createConnectionService.create(newConnection);
    var dto = mapper.toDto(created);
    var uri = URI.create("/api/users/" + userId + "/connections/" + dto.id());
    return ResponseEntity.created(uri).body(dto);
  }

  @PatchMapping("/{connectionId}")
  public ResponseEntity<ConnectionResponse> patch(
      @PathVariable String userId,
      @PathVariable String connectionId,
      @Valid @RequestBody ConnectionUpdateRequest connectionUpdate) {
    var partial = mapper.toPartial(connectionUpdate);
    updateConnectionService.update(Id.of(connectionId), partial);
    return ResponseEntity.ok().build();
  }

}