package kood.matchme.backend.feature.connection.controllers.v1;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import kood.matchme.backend.feature.connection.dto.v1.*;

@RestController
@RequestMapping("/api/v1/users/{userId}/connections")
@PreAuthorize("#userId == authentication.principal")
public class ConnectionByUserIdController {

  @GetMapping
  public ResponseEntity<List<String>> get(
      @PathVariable String userId) {
    return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
  }

  @PostMapping
  public ResponseEntity<ConnectionGet> post(
      @PathVariable String userId,
      @Valid @RequestBody ConnectionCreate connection) {
    return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
  }

  @PutMapping("/{connectionId}")
  public ResponseEntity<ConnectionGet> put(
      @PathVariable String userId,
      @PathVariable String connectionId,
      @Valid @RequestBody ConnectionCreate connection) {
    return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
  }

  @PatchMapping("/{connectionId}")
  public ResponseEntity<ConnectionGet> patch(
      @PathVariable String userId,
      @PathVariable String connectionId,
      @Valid @RequestBody ConnectionUpdate connection) {
    return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
  }

  @DeleteMapping("/{connectionId}")
  public ResponseEntity<String> delete(
      @PathVariable String userId,
      @PathVariable String connectionId) {
    return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
  }

}
