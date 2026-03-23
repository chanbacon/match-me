package kood.matchme.backend.feature.preference.controllers.v1;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import kood.matchme.backend.feature.preference.dto.v1.*;
import kood.matchme.backend.feature.preference.services.PreferenceService;

@RestController
@RequestMapping("/api/v1/users/{userId}/preference")
@PreAuthorize("#userId == authentication.principal")
@RequiredArgsConstructor
public class UserPreferenceController {

  private final PreferenceService preferenceService;

  @GetMapping
  public ResponseEntity<PreferenceGet> get(
      @PathVariable String userId) {
    var preference = preferenceService.getByUserId(userId);
    return ResponseEntity.ok(preference);
  }

  @PostMapping
  public ResponseEntity<PreferenceGet> post(
      @PathVariable String userId,
      @Valid @RequestBody PreferenceCreate preferenceCreate) {
    var created = preferenceService.create(userId, preferenceCreate);
    return ResponseEntity
        .created(URI.create("/api/v1/users/" + userId + "/preference"))
        .body(created);
  }

  @PutMapping
  public ResponseEntity<PreferenceGet> put(
      @PathVariable String userId,
      @Valid @RequestBody PreferenceCreate preferenceCreate) {
    var replaced = preferenceService.replace(userId, preferenceCreate);
    return ResponseEntity.ok(replaced);
  }

  @PatchMapping
  public ResponseEntity<PreferenceGet> patch(
      @PathVariable String userId,
      @Valid @RequestBody PreferenceUpdate preferenceUpdate) {
    var updated = preferenceService.update(userId, preferenceUpdate);
    return ResponseEntity.ok(updated);
  }

}
