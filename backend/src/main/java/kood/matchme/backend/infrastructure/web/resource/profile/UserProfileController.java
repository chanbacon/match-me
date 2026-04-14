package kood.matchme.backend.infrastructure.web.resource.profile;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;
import kood.matchme.backend.application.port.in.userdata.ProfileUseCase;
import kood.matchme.backend.domain.model.valueobject.Id;
import kood.matchme.backend.infrastructure.mapper.domain.ProfileMapper;
import kood.matchme.backend.infrastructure.web.resource.Auth;
import kood.matchme.backend.infrastructure.web.resource.Full;

@RestController
@RequestMapping("/api/users/{userId}/profile")
@RequiredArgsConstructor
public class UserProfileController {

  private final ProfileUseCase profileService;
  private final ProfileMapper mapper;

  @GetMapping
  public ResponseEntity<ProfileResponse> get(@PathVariable String userId) {
    var callerId = Auth.getId();
    var profile = profileService.get(callerId, Id.of(userId));
    var dto = mapper.toDto(profile);
    return ResponseEntity.ok(dto);
  }

  @PostMapping
  public ResponseEntity<ProfileResponse> post(
      @PathVariable String userId,
      @Validated(Full.class) @RequestBody ProfileRequest request) {
    var callerId = Auth.getId();
    var newProfile = mapper.toNew(request);
    var created = profileService.create(callerId, newProfile);
    var dto = mapper.toDto(created);
    var uri = URI.create("/api/users/" + userId + "/profile/" + dto.id());
    return ResponseEntity.created(uri).body(dto);
  }

  @PutMapping
  public ResponseEntity<ProfileResponse> put(
      @PathVariable String userId,
      @Validated(Full.class) @RequestBody ProfileRequest request) {
    var callerId = Auth.getId();
    var newProfile = mapper.toNew(request);
    var replaced = profileService.replace(callerId, newProfile);
    var dto = mapper.toDto(replaced);
    return ResponseEntity.ok(dto);
  }

  @PatchMapping
  public ResponseEntity<ProfileResponse> patch(
      @PathVariable String userId,
      @Validated @RequestBody ProfileRequest request) {
    var callerId = Auth.getId();
    var update = mapper.toPartial(request);
    var updated = profileService.update(callerId, update);
    var dto = mapper.toDto(updated);
    return ResponseEntity.ok(dto);
  }

}
