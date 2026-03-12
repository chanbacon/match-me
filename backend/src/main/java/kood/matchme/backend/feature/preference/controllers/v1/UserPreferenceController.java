package kood.matchme.backend.feature.preference.controllers.v1;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import kood.matchme.backend.feature.preference.dto.v1.*;

@RestController
@RequestMapping("/api/v1/users/{userId}/preference")
@PreAuthorize("#userId == authentication.principal")
public class UserPreferenceController {

  @GetMapping
  public ResponseEntity<PreferenceGet> get(
      @PathVariable String userId) {
    return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
  }

  @PostMapping
  public ResponseEntity<PreferenceGet> post(
      @PathVariable String userId,
      @Valid @RequestBody PreferenceCreate preference) {
    return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
  }

  @PutMapping
  public ResponseEntity<PreferenceGet> put(
      @PathVariable String userId,
      @Valid @RequestBody PreferenceCreate preference) {
    return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
  }

  @PatchMapping
  public ResponseEntity<PreferenceGet> patch(
      @PathVariable String userId,
      @Valid @RequestBody PreferenceUpdate preference) {
    return ResponseEntity.status(HttpStatus.NOT_IMPLEMENTED).build();
  }

}
