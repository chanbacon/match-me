package kood.matchme.backend.feature.profile.controllers.v1;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import kood.matchme.backend.feature.profile.dto.v1.*;
import kood.matchme.backend.feature.profile.services.ProfileService;

@RestController
@RequestMapping("/api/v1/users/{userId}/profile")
@PreAuthorize("#userId == authentication.principal")
@RequiredArgsConstructor
public class UserProfileController {

  private final ProfileService profileService;

  @GetMapping
  public ResponseEntity<ProfileGet> get(
      @PathVariable String userId) {
    var profile = profileService.getByUserId(userId);
    return ResponseEntity.ok(profile);
  }

  @PostMapping
  public ResponseEntity<ProfileGet> post(
      @PathVariable String userId,
      @Valid @RequestBody ProfileCreate profileCreate) {
    var created = profileService.create(userId, profileCreate);
    return ResponseEntity
        .created(URI.create("/api/v1/users/" + userId + "/profile"))
        .body(created);
  }

  @PutMapping
  public ResponseEntity<ProfileGet> put(
      @PathVariable String userId,
      @Valid @RequestBody ProfileCreate profileCreate) {
    var replaced = profileService.replace(userId, profileCreate);
    return ResponseEntity.ok(replaced);
  }

  @PatchMapping
  public ResponseEntity<ProfileGet> patch(
      @PathVariable String userId,
      @Valid @RequestBody ProfileUpdate profileUpdate) {
    var updated = profileService.update(userId, profileUpdate);
    return ResponseEntity.ok(updated);
  }

}
