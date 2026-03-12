package kood.matchme.backend.feature.bio.controllers.v1;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import kood.matchme.backend.feature.bio.dto.v1.*;
import kood.matchme.backend.feature.bio.services.BioService;

@RestController
@RequestMapping("/api/v1/users/{userId}/bio")
@PreAuthorize("#userId == authentication.principal")
@RequiredArgsConstructor
public class UserBioController {

  private final BioService bioService;

  @GetMapping
  public ResponseEntity<BioGet> get(
      @PathVariable String userId) {
    var bio = bioService.getByUserId(userId);
    return ResponseEntity.ok(bio);
  }

  @PostMapping
  public ResponseEntity<BioGet> post(
      @PathVariable String userId,
      @Valid @RequestBody BioCreate bioCreate) {
    var created = bioService.create(userId, bioCreate);
    return ResponseEntity
        .created(URI.create("/api/v1/users/" + userId + "/bio"))
        .body(created);
  }

  @PutMapping
  public ResponseEntity<BioGet> put(
      @PathVariable String userId,
      @Valid @RequestBody BioCreate bioCreate) {
    var replaced = bioService.replace(userId, bioCreate);
    return ResponseEntity.ok(replaced);
  }

  @PatchMapping
  public ResponseEntity<BioGet> patch(
      @PathVariable String userId,
      @Valid @RequestBody BioUpdate bioUpdate) {
    var updated = bioService.update(userId, bioUpdate);
    return ResponseEntity.ok(updated);
  }

}
