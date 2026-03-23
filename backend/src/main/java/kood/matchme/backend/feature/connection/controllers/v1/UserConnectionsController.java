package kood.matchme.backend.feature.connection.controllers.v1;

import java.net.URI;
import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import kood.matchme.backend.feature.connection.dto.v1.*;
import kood.matchme.backend.feature.connection.services.ConnectionService;

@RestController
@RequestMapping("/api/v1/users/{userId}/connections")
@PreAuthorize("#userId == authentication.principal")
@RequiredArgsConstructor
public class UserConnectionsController {

  private final ConnectionService connectionService;

  @GetMapping
  public ResponseEntity<List<ConnectionGet>> get(
      @PathVariable String userId) {
    var connections = connectionService.getByUserId(userId);
    return ResponseEntity.ok(connections);
  }

  @PostMapping
  public ResponseEntity<ConnectionGet> post(
      @PathVariable String userId,
      @Valid @RequestBody ConnectionCreate connectionCreate) {
    var connection = connectionService.create(userId, connectionCreate);
    return ResponseEntity
      .created(URI.create("/api/v1/users/" + connection.getInitiatorId() + "/connections/" + connection.getId()))
      .body(connection);
  }

  @PatchMapping("/{connectionId}")
  public ResponseEntity<ConnectionGet> patch(
      @PathVariable String userId,
      @PathVariable String connectionId,
      @Valid @RequestBody ConnectionUpdate connectionUpdate) {
    var connection = connectionService.update(userId, connectionId, connectionUpdate);
    return ResponseEntity.ok(connection);
  }

  @DeleteMapping("/{connectionId}")
  public ResponseEntity<ConnectionGet> delete(
      @PathVariable String userId,
      @PathVariable String connectionId) {
    connectionService.delete(userId, connectionId);
    return ResponseEntity.noContent().build();
  }

}
