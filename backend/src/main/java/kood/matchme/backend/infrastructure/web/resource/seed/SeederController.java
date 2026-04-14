package kood.matchme.backend.infrastructure.web.resource.seed;

import java.net.URI;
import java.util.List;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import kood.matchme.backend.application.port.in.user.SeedUsersUseCase;
import kood.matchme.backend.infrastructure.mapper.domain.SeedResultMapper;
import lombok.RequiredArgsConstructor;

@Profile({ "dev", "dev-docker" })
@RestController
@RequestMapping("/api/seed")
@RequiredArgsConstructor
public class SeederController {

  private final SeedUsersUseCase seedUsersUseCase;
  private final SeedResultMapper mapper;

  @GetMapping
  public ResponseEntity<List<SeederResponse>> seed(
      @RequestParam(defaultValue = "5") int amount) {
    var users = seedUsersUseCase.seed(amount);
    var dtos = users.parallelStream()
        .map(mapper::toDto)
        .toList();
    return ResponseEntity.created(URI.create("/api/me")).body(dtos);
  }

  @GetMapping("/connections")
  public ResponseEntity<String> connections() {

    return ResponseEntity.created(URI.create("/api/me")).build();
  }

  @DeleteMapping
  public ResponseEntity<String> delete() {
    seedUsersUseCase.purge();
    return ResponseEntity.ok().build();
  }

}
