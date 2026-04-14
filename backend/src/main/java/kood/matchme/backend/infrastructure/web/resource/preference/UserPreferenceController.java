package kood.matchme.backend.infrastructure.web.resource.preference;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;
import kood.matchme.backend.application.port.in.userdata.PreferenceUseCase;
import kood.matchme.backend.infrastructure.mapper.domain.PreferenceMapper;
import kood.matchme.backend.infrastructure.web.resource.Auth;
import kood.matchme.backend.infrastructure.web.resource.Full;

@RestController
@RequestMapping("/api/users/{userId}/preference")
@PreAuthorize("#userId == authentication.principal")
@RequiredArgsConstructor
public class UserPreferenceController {

  private final PreferenceUseCase preferenceService;
  private final PreferenceMapper mapper;

  @GetMapping
  public ResponseEntity<PreferenceResponse> get(@PathVariable String userId) {
    var callerId = Auth.getId();
    var preference = preferenceService.get(callerId);
    var dto = mapper.toDto(preference);
    return ResponseEntity.ok(dto);
  }

  @PostMapping
  public ResponseEntity<PreferenceResponse> post(
      @PathVariable String userId,
      @Validated(Full.class) @RequestBody PreferenceRequest request) {
    var callerId = Auth.getId();
    var newPreference = mapper.toNew(request);
    var created = preferenceService.create(callerId, newPreference);
    var dto = mapper.toDto(created);
    var uri = URI.create("/api/users/" + userId + "/preference/" + dto.id());
    return ResponseEntity.created(uri).body(dto);
  }

  @PutMapping
  public ResponseEntity<PreferenceResponse> put(
      @PathVariable String userId,
      @Validated(Full.class) @RequestBody PreferenceRequest request) {
    var callerId = Auth.getId();
    var newPreference = mapper.toNew(request);
    var replaced = preferenceService.replace(callerId, newPreference);
    var dto = mapper.toDto(replaced);
    return ResponseEntity.ok(dto);
  }

  @PatchMapping
  public ResponseEntity<PreferenceResponse> patch(
      @PathVariable String userId,
      @Validated @RequestBody PreferenceRequest request) {
    var callerId = Auth.getId();
    var update = mapper.toPartial(request);
    var updated = preferenceService.update(callerId, update);
    var dto = mapper.toDto(updated);
    return ResponseEntity.ok(dto);
  }

}