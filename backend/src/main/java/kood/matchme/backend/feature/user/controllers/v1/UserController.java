package kood.matchme.backend.feature.user.controllers.v1;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import lombok.RequiredArgsConstructor;

import kood.matchme.backend.feature.common.exceptions.ResourceNotFound;
import kood.matchme.backend.feature.user.dto.UserGet;
import kood.matchme.backend.feature.user.services.UserService;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

  private final UserService userService;

  @GetMapping("/{id}")
  public ResponseEntity<UserGet> get(@PathVariable String id)
      throws ResourceNotFound {

    var user = userService.getById(id);
    return ResponseEntity.ok(user);
  }

}
