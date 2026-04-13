package kood.matchme.backend.infrastructure.web.resource.bio;

import java.net.URI;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import lombok.RequiredArgsConstructor;

import kood.matchme.backend.application.port.in.userdata.BioUseCase;
import kood.matchme.backend.infrastructure.mapper.domain.BioMapper;
import kood.matchme.backend.infrastructure.web.resource.Auth;
import kood.matchme.backend.infrastructure.web.resource.Full;

@RestController
@RequestMapping("/api/users/{userId}/bio")
@PreAuthorize("#userId == authentication.principal")
@RequiredArgsConstructor
public class UserBioController {

  private final BioUseCase bioService;
  private final BioMapper mapper;

  @GetMapping
  public ResponseEntity<BioResponse> get(
      @PathVariable String userId) {
    var callerId = Auth.getId();
    var bio = bioService.get(callerId);
    var dto = mapper.toDto(bio);
    return ResponseEntity.ok(dto);
  }

  @PostMapping
  public ResponseEntity<BioResponse> post(
      @PathVariable String userId,
      @Validated(Full.class) @RequestBody BioRequest request) {
    var callerId = Auth.getId();
    var update = mapper.toNew(request);
    var updated = bioService.create(callerId, update);
    var dto = mapper.toDto(updated);
    var uri = URI.create("/api/users/" + userId + "/bio/" + dto.id());
    return ResponseEntity.created(uri).body(dto);
  }

  @PutMapping
  public ResponseEntity<BioResponse> put(
      @PathVariable String userId,
      @Validated(Full.class) @RequestBody BioRequest request) {
    var callerId = Auth.getId();
    var update = mapper.toNew(request);
    var updated = bioService.replace(callerId, update);
    var dto = mapper.toDto(updated);
    return ResponseEntity.ok(dto);
  }

  @PatchMapping
  public ResponseEntity<BioResponse> patch(
      @PathVariable String userId,
      @Validated @RequestBody BioRequest request) {
    var callerId = Auth.getId();
    var update = mapper.toPartial(request);
    var updated = bioService.update(callerId, update);
    var dto = mapper.toDto(updated);
    return ResponseEntity.ok(dto);
  }

}
